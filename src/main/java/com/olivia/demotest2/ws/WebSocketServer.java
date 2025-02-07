package com.olivia.demotest2.ws;


import com.alibaba.fastjson.JSONObject;
import com.olivia.demotest2.Service.ChatService;
import com.olivia.demotest2.Service.ConversationService;
import com.olivia.demotest2.common.BaseContext;
import com.olivia.demotest2.config.GetHttpSessionConfig;
import com.olivia.demotest2.entity.ChatMessage;
import com.olivia.demotest2.entity.Conversation;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@ServerEndpoint(value = "/ws/chat")
@Component
public class WebSocketServer {

    // 记录用户与 WebSocket 会话的映射
    private static final ConcurrentHashMap<String, WebSocketServer> webSocketMap = new ConcurrentHashMap<>();

    // 由于 @ServerEndpoint 不能使用 @Autowired，手动获取 Spring Bean
    private static ChatService chatService;
    private static ConversationService conversationService;
    private static RedisTemplate<String, Object> redisTemplate;

    private Session session; // WebSocket 会话
    private HttpSession httpSession; // HTTP 会话
    private Long userId; // 当前用户 ID
    private long lastHeartbeatTime; // 上次心跳时间

    private static final long HEARTBEAT_TIMEOUT = 30 * 1000; // 心跳超时时间

    @Autowired
    public void setServices(ChatService chatService, ConversationService conversationService, RedisTemplate<String, Object> redisTemplate) {
        WebSocketServer.chatService = chatService;
        WebSocketServer.conversationService = conversationService;
        WebSocketServer.redisTemplate = redisTemplate;
    }

    @OnOpen
    public void onOpen(Session session, EndpointConfig config) {
        this.session = session;
        //this.httpSession = (HttpSession) config.getUserProperties().get(HttpSession.class.getName());
        this.lastHeartbeatTime = System.currentTimeMillis();

        // 从 HTTP 会话中获取用户 ID
        //this.userId = (Long) this.httpSession.getAttribute("userId");
        this.userId= BaseContext.getCurrentId();
        if (userId == null) {
            log.error("用户未登录，无法建立 WebSocket 连接");
            return;
        }

        // 将用户 ID 和当前 WebSocket 会话关联
        webSocketMap.put(userId.toString(), this);
        log.info("用户 {} 已连接，当前在线用户数：{}", userId, webSocketMap.size());

        // 推送离线消息
        sendOfflineMessages(userId);
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        if (message.isEmpty()) return;

        JSONObject jsonObject = JSONObject.parseObject(message);
        if (!jsonObject.containsKey("type")) return;

        String type = jsonObject.getString("type");
        switch (type) {
            case "heartbeat":
                handleHeartbeat(jsonObject);
                break;
            case "chat":
                handleChatMessage(jsonObject);
                break;
            case "recall":
                handleRecallMessage(jsonObject);
                break;
            case "delete":
                handleDeleteMessage(jsonObject);
                break;
            default:
                log.warn("未知的消息类型：{}", type);
        }
    }

    @OnError
    public void onError(Throwable error) {
        log.error("用户 {} 的连接发生错误：{}", userId, error.getMessage());
        error.printStackTrace();
    }

    @OnClose
    public void onClose() {
        if (userId != null) {
            webSocketMap.remove(userId.toString());
            log.info("用户 {} 已断开连接，当前在线用户数：{}", userId, webSocketMap.size());
        }
    }

    @Scheduled(fixedDelay = 10000) // 每隔 10 秒检查一次心跳
    private static void checkHeartbeat() {
        long currentTime = System.currentTimeMillis();
        webSocketMap.forEach((key, endpoint) -> {
            if (currentTime - endpoint.lastHeartbeatTime > HEARTBEAT_TIMEOUT) {
                log.error("用户 {} 心跳超时，强制断开连接", endpoint.userId);
                endpoint.onClose();
            }
        });
    }

    /**
     * 处理心跳消息
     */
    private void handleHeartbeat(JSONObject jsonObject) {
        this.lastHeartbeatTime = System.currentTimeMillis();
        jsonObject.put("heartbeat", "success");
        jsonObject.put("sendType", "callback");
        sendObject(jsonObject);
    }

    /**
     * 处理聊天消息
     */
    private void handleChatMessage(JSONObject jsonObject) {
        ChatMessage chatMessage = JSONObject.parseObject(jsonObject.getString("message"), ChatMessage.class);
        if (chatMessage == null) return;

        // 保存消息
        chatService.saveMessage(chatMessage);

        // 更新会话并推送
        updateAndPushConversation(chatMessage);
    }

    /**
     * 处理撤回消息
     */
    private void handleRecallMessage(JSONObject jsonObject) {
        long messageId = Long.parseLong(jsonObject.getString("message"));
        ChatMessage chatMessage = chatService.getMessageById(messageId);
        if (chatMessage == null) return;

        chatMessage.setIsRecalled(true);
        chatService.saveMessage(chatMessage);

        //推送被撤回的消息
        pushChatMessageToUser(chatMessage, chatMessage.getSender());
        pushChatMessageToUser(chatMessage, chatMessage.getReceiver());

        //检查一下撤回的消息是不是最新消息
        Conversation conversation1 = conversationService.findByUserIdAndTargetId(chatMessage.getSender(), chatMessage.getReceiver());
        if(conversation1.getLastMessage().equals(chatMessage.getContent())){
            String content = chatService.getChatHistory(chatMessage.getSender(), chatMessage.getReceiver()).get(0).getContent();
            conversation1.setLastMessage(content);
            //两个用户的会话都要更新
            conversationService.saveConversation(conversation1);
            Conversation conversation2 = conversationService.findByUserIdAndTargetId(chatMessage.getReceiver(), chatMessage.getSender());
            conversation2.setLastMessage(content);
            conversationService.saveConversation(conversation2);

            //推送会话给双方用户
            pushConversationToUser(chatMessage.getSender(), conversation1);
            pushConversationToUser(chatMessage.getReceiver(), conversation2);
        }
    }

    private void pushChatMessageToUser(ChatMessage chatMessage, Long userId) {
        WebSocketServer webSocketServer = webSocketMap.get(userId.toString());
        if (webSocketServer != null) {
            webSocketServer.sendObject(chatMessage);
        }
    }

    /**
     * 处理删除消息
     */
    private void handleDeleteMessage(JSONObject jsonObject) {
        long messageId = Long.parseLong(jsonObject.getString("message"));
        chatService.deleteMessage(messageId, userId);

        //检查一下删除的消息是不是最新消息
        ChatMessage chatMessage = chatService.getMessageById(messageId);
        Conversation conversation;
        if(chatMessage.getSender().equals(userId)){
            conversation = conversationService.findByUserIdAndTargetId(userId, chatMessage.getReceiver());
        }else{
            conversation = conversationService.findByUserIdAndTargetId(chatMessage.getReceiver(), userId);
        }
        if(conversation.getLastMessage().equals(chatMessage.getContent())){
            String content = chatService.getChatHistory(chatMessage.getSender(), chatMessage.getReceiver()).get(0).getContent();
        }
        conversationService.saveConversation(conversation);
        pushConversationToUser(userId, conversation);
    }

    /**
     * 更新会话并推送给接收者
     */
    private void updateAndPushConversation(ChatMessage chatMessage) {
        //修改当前用户的会话
        Long receiverId = chatMessage.getReceiver();
        Conversation currentConversation = conversationService.findByUserIdAndTargetId(userId, receiverId);
        if (currentConversation == null) return;
        currentConversation.setLastMessage(chatMessage.getContent());
        currentConversation.setLastMessageTimestamp(System.currentTimeMillis());
        conversationService.saveConversation(currentConversation);

        //修改接收者的会话
        Conversation conversation = conversationService.findByUserIdAndTargetId(receiverId, userId);

        // 更新会话
        conversation.setLastMessage(chatMessage.getContent());
        currentConversation.setLastMessageTimestamp(System.currentTimeMillis());
        conversation.setUnreadCount(conversation.getUnreadCount() + 1);
        conversationService.saveConversation(conversation);

        // 推送给接收者
        pushConversationToUser(receiverId, conversation);
    }

    /**
     * 推送会话给指定用户
     */
    private void pushConversationToUser(Long userId, Conversation conversation) {
        String key = userId.toString();
        if (webSocketMap.containsKey(key)) {
            webSocketMap.get(key).sendObject(conversation);
        } else {
            // 用户不在线，存储离线消息
            //如果有重复，覆盖重复的会话

            String redisKey = "offline_messages:" + userId;
            List<Object> objects = redisTemplate.opsForList().range(redisKey, 0, -1);

            // 转换为 List<Conversation>
            List<Conversation> conversations = new ArrayList<>();
            if (objects != null) {
                for (Object obj : objects) {
                    if (obj instanceof Conversation) {
                        conversations.add((Conversation) obj);
                    } else {
                        // 反序列化（如果 Redis 存储的不是 Java 对象，而是 JSON 字符串）
                        conversations.add(JSONObject.parseObject(obj.toString(), Conversation.class));
                    }
                }
            }

            boolean replaced = false;
            for (int i = 0; i < conversations.size(); i++) {
                if (conversations.get(i).getId().equals(conversation.getId())) {
                    // 替换旧的会话
                    redisTemplate.opsForList().set(redisKey, i, conversation);
                    replaced = true;
                    break;
                }
            }
            if (!replaced) {
                // 没找到相同 targetId 的会话，则追加
                redisTemplate.opsForList().rightPush(redisKey, conversation);
            }
            log.info("用户 {} 不在线，会话已存储到 Redis", userId);
        }
    }

    /**
     * 发送离线消息
     */
    private void sendOfflineMessages(Long userId) {
        String key = "offline_messages:" + userId;
        List<Object> conversations = redisTemplate.opsForList().range(key, 0, -1);
        if (conversations != null && !conversations.isEmpty()) {
            conversations.forEach(conversation -> sendObject(conversation));
            redisTemplate.delete(key);
            log.info("用户 {} 的离线消息已推送", userId);
        }
    }

    /**
     * 发送对象给客户端
     */
    private void sendObject(Object object) {
        try {
            this.session.getBasicRemote().sendText(object.toString());
        } catch (IOException e ) {
            log.error("发送消息失败：{}", e.getMessage());
        }
    }
}