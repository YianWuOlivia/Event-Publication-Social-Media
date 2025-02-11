package com.olivia.demotest2.ws;


import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.olivia.demotest2.Service.ChatService;
import com.olivia.demotest2.Service.ConversationService;
import com.olivia.demotest2.Service.GroupChatService;
import com.olivia.demotest2.Service.GroupMemberService;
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
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@Slf4j
@ServerEndpoint(value = "/ws/chat")
@Component
public class WebSocketServer {

    // 记录用户与 WebSocket 会话的映射
    private static final ConcurrentHashMap<String, WebSocketServer> webSocketMap = new ConcurrentHashMap<>();

    private static final ConcurrentHashMap<Long, CopyOnWriteArrayList<WebSocketServer>> groupChatMap = new ConcurrentHashMap<>();


    // 由于 @ServerEndpoint 不能使用 @Autowired，手动获取 Spring Bean
    private static ChatService chatService;
    private static ConversationService conversationService;
    private static GroupChatService groupChatService;
    private static GroupMemberService groupMemberService;
    private static RedisTemplate<String, Object> redisTemplate;

    private Session session; // WebSocket 会话
    private Long userId; // 当前用户 ID
    private long lastHeartbeatTime; // 上次心跳时间

    private static final long HEARTBEAT_TIMEOUT = 30 * 1000; // 心跳超时时间

    @Autowired
    public void setServices(ChatService chatService, ConversationService conversationService, GroupChatService groupChatService,GroupMemberService groupMemberService,RedisTemplate<String, Object> redisTemplate) {
        WebSocketServer.chatService = chatService;
        WebSocketServer.conversationService = conversationService;
        WebSocketServer.groupChatService = groupChatService;
        WebSocketServer.groupMemberService = groupMemberService;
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

        // 获取用户所有关联群组（包括创建的和加入的）
        Set<Long> userGroups = new HashSet<>();
        userGroups.addAll(groupMemberService.getUserGroups(userId));    // 加入的群组
        userGroups.addAll(groupChatService.getGroupsCreatedByUser(userId)); // 创建的群组

        userGroups.forEach(groupId ->
                groupChatMap.computeIfAbsent(groupId, k -> new CopyOnWriteArrayList<>()).add(this)
        );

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
            case "group_chat":
                handleGroupChatMessage(jsonObject);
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

        for (List<WebSocketServer> groupMembers : groupChatMap.values()) {
            groupMembers.remove(this);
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
        sendMessage("HEARTBEAT",jsonObject);
    }

    private void handleGroupChatMessage(JSONObject jsonObject) {
        ChatMessage chatMessage = JSONObject.parseObject(jsonObject.getString("message"), ChatMessage.class);
        if (chatMessage == null || chatMessage.getGroupId() == null) return;

        chatMessage.setIsGroupChat(true);
        chatService.saveMessage(chatMessage);

        Long groupId = chatMessage.getGroupId();
        List<Long> memberIds = groupMemberService.getGroupMemberIds(groupId);

        // 处理@所有人
        if (chatMessage.getContent().contains("@所有人")) {
            chatMessage.setMentionedUsers(memberIds);
        }

        // 获取在线成员
        CopyOnWriteArrayList<WebSocketServer> onlineMembers = groupChatMap.getOrDefault(groupId, new CopyOnWriteArrayList<>());
        Set<Long> onlineUserIds = onlineMembers.stream().map(m -> m.userId).collect(Collectors.toSet());

        memberIds.stream()
                .filter(memberId -> !memberId.equals(chatMessage.getSender()))
                .forEach(memberId -> {
                    if (onlineUserIds.contains(memberId)) {
                        onlineMembers.stream()
                                .filter(m -> m.userId.equals(memberId))
                                .findFirst()
                                .ifPresent(m -> m.sendMessage("GROUP_CHAT", chatMessage));
                    } else {
                        saveGroupOfflineMessage(memberId, chatMessage);
                    }
                });
    }

    private void saveGroupOfflineMessage(Long userId, ChatMessage message) {
        String redisKey = "offline:group:" + userId;
        redisTemplate.opsForList().rightPush(redisKey, message);
        log.info("存储群聊离线消息，用户：{}，群组：{}", userId, message.getGroupId());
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
            pushConversationToUser(chatMessage.getSender(), conversation1,"RECALL");
            pushConversationToUser(chatMessage.getReceiver(), conversation2,"RECALL");
        }
    }

    private void pushChatMessageToUser(ChatMessage chatMessage, Long userId) {
        WebSocketServer webSocketServer = webSocketMap.get(userId.toString());
        if (webSocketServer != null) {
            webSocketServer.sendMessage("RECALL",chatMessage);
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
            conversation.setLastMessage(content);
            pushConversationToUser(userId, conversation,"DELETE");
        }
        conversationService.saveConversation(conversation);

    }

    /**
     * 更新会话并推送给接收者
     */
    private void updateAndPushConversation(ChatMessage chatMessage) {
        //修改当前用户的会话
        Long receiverId = chatMessage.getReceiver();
        Conversation currentConversation = conversationService.findByUserIdAndTargetId(userId, receiverId);
        if (currentConversation == null) return;

        // 如果是陌生人会话并且已经发送了第一条消息，对方还未回复，拒绝发送
        if (currentConversation.getRelationType().equals("STRANGER") && currentConversation.getFirstMessageSent()&& !currentConversation.getReplied()&&!currentConversation.getIsActivityContact()) {
            sendMessage("RESTRICTION", "在对方回复或关注你之前，你只能发送一条消息");
        }

        currentConversation.setLastMessage(chatMessage.getContent());
        currentConversation.setLastMessageTimestamp(System.currentTimeMillis());
        conversationService.saveConversation(currentConversation);

        //修改接收者的会话
        Conversation conversation = conversationService.findByUserIdAndTargetId(receiverId, userId);

        // 更新会话
        conversation.setLastMessage(chatMessage.getContent());
        currentConversation.setLastMessageTimestamp(System.currentTimeMillis());
        conversation.setUnreadCount(conversation.getUnreadCount() + 1);
        conversation.setRelationType(currentConversation.getRelationType());

        //如果是陌生人会话，加上限制
        if (currentConversation.getRelationType().equals("STRANGER") && !currentConversation.getFirstMessageSent()) {
            currentConversation.setFirstMessageSent(true);
            conversation.setReplied(true);
        }else if(conversation.getRelationType().equals("STRANGER")&& !conversation.getFirstMessageSent()&& conversation.getReplied()){
            currentConversation.setReplied(true);
        }
        conversationService.saveConversation(currentConversation);
        conversationService.saveConversation(conversation);

        // 推送给接收者
        pushConversationToUser(receiverId, conversation,"CHAT");
    }

    /**
     * 推送会话给指定用户
     */
    private void pushConversationToUser(Long userId, Conversation conversation,String type) {
        String key = userId.toString();
        if (webSocketMap.containsKey(key)) {
            webSocketMap.get(key).sendMessage(type,conversation);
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
        // 单聊离线消息
        String chatKey = "offline:chat:" + userId;
        processOfflineMessages(chatKey, "CONVERSATION");

        // 群聊离线消息
        String groupKey = "offline:group:" + userId;
        processOfflineMessages(groupKey, "GROUP_CHAT");
    }

    private void processOfflineMessages(String redisKey, String messageType) {
        List<Object> messages = redisTemplate.opsForList().range(redisKey, 0, -1);
        if (messages != null && !messages.isEmpty()) {
            messages.forEach(msg -> sendMessage(messageType, msg));
            redisTemplate.delete(redisKey);
            log.info("已推送离线消息，类型：{}，用户：{}", messageType, userId);
        }
    }

    private void sendMessage(String type, Object data) {
        try {
            JSONObject json = new JSONObject();
            json.put("type", type);
            json.put("data", data);
            session.getBasicRemote().sendText(json.toJSONString());
        } catch (IOException e) {
            log.error("消息发送失败，用户：{}，类型：{}", userId, type);
        }
    }

    /**
     * 发送对象给客户端
     */
    private void sendObject(String type, Object object) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String jsonMessage = objectMapper.writeValueAsString(Map.of("type", type, "data", object.toString()));
            this.session.getBasicRemote().sendText(jsonMessage);
        } catch (IOException e) {
            log.error("发送消息失败：{}", e.getMessage());
        }
    }
}