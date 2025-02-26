package com.olivia.demotest2.ws;


import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.olivia.demotest2.Service.*;
import com.olivia.demotest2.common.BaseContext;
import com.olivia.demotest2.config.GetHttpSessionConfig;
import com.olivia.demotest2.entity.ChatListItem;
import com.olivia.demotest2.entity.ChatMessage;
import com.olivia.demotest2.entity.Conversation;
import com.olivia.demotest2.entity.GroupMember;
import com.olivia.demotest2.response.InteractMessage;
import com.olivia.demotest2.response.SystemMessage;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@ServerEndpoint(value = "/ws/chat")
@Component
public class WebSocketServer {

    //region 状态配置
    // 记录用户与 WebSocket 会话的映射
    public static final ConcurrentHashMap<Long, WebSocketServer> webSocketMap = new ConcurrentHashMap<>();

    public static final ConcurrentHashMap<Long, CopyOnWriteArrayList<WebSocketServer>> groupChatMap = new ConcurrentHashMap<>();

    // 由于 @ServerEndpoint 不能使用 @Autowired，手动获取 Spring Bean
    private static ChatService chatService;
    private static ConversationService conversationService;
    private static GroupChatService groupChatService;
    private static GroupMemberService groupMemberService;
    private static UserService userService;
    private static RedisTemplate<String, Object> redisTemplate;

    private Session session; // WebSocket 会话
    private Long userId; // 当前用户 ID
    private long lastHeartbeatTime; // 上次心跳时间

    private static final long HEARTBEAT_TIMEOUT = 30 * 1000; // 心跳超时时间

    @Autowired
    public void setServices(ChatService chatService, ConversationService conversationService, GroupChatService groupChatService,GroupMemberService groupMemberService,UserService userService,RedisTemplate<String, Object> redisTemplate) {
        WebSocketServer.chatService = chatService;
        WebSocketServer.conversationService = conversationService;
        WebSocketServer.groupChatService = groupChatService;
        WebSocketServer.groupMemberService = groupMemberService;
        WebSocketServer.userService= userService;
        WebSocketServer.redisTemplate = redisTemplate;
    }
    //endregion

    //region ws 事件处理
    /**
     * 用户上线建立连接
     * @param session WebSocket 会话
     */
    @OnOpen
    public void onOpen(Session session) {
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
        webSocketMap.put(userId, this);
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

    /**
     * 用户发送消息
     * @param message 消息内容
     * @param session WebSocket 会话
     */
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

    /**
     * 用户发生错误
     * @param error 错误信息
     */
    @OnError
    public void onError(Throwable error) {
        log.error("用户 {} 的连接发生错误：{}", userId, error.getMessage());
        error.printStackTrace();
    }

    /**
     * 用户下线断开连接
     */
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
    //endregion

    //region 私聊消息处理
    /**
     * 处理聊天消息
     */
    private void handleChatMessage(JSONObject jsonObject) {
        ChatMessage chatMessage = JSONObject.parseObject(jsonObject.getString("message"), ChatMessage.class);
        if (chatMessage == null) return;

        //保存消息
        chatMessage.setTimestamp(System.currentTimeMillis());
        chatService.saveMessage(chatMessage);

        // 更新会话并推送
        updateConversationAndPush(chatMessage);
    }

    /**
     * 更新会话并推送给接收者
     */
    private void updateConversationAndPush(ChatMessage chatMessage) {
        //1.取出自己的会话
        Long receiverId = chatMessage.getReceiver();
        Conversation currentConversation = conversationService.findByUserIdAndTargetId(userId, receiverId);
        if (currentConversation == null) return;

        // 1.1  先校验陌生人对话规则：如果是陌生人会话并且已经发送了第一条消息，对方还未回复，拒绝发送
        if (currentConversation.getRelationType().equals("STRANGER") && currentConversation.getFirstMessageSent()&& !currentConversation.getReplied()&&!currentConversation.getIsActivityContact()) {
            sendMessage("RESTRICTION", "在对方回复或关注你之前，你只能发送一条消息");
        }

        //1.2 更新自己的会话
        currentConversation.setLastMessage(chatMessage.getContent());
        currentConversation.setLastMessageTimestamp(System.currentTimeMillis());
        conversationService.saveConversation(currentConversation);

        //2.取出接收者的会话
        Conversation conversation = conversationService.findByUserIdAndTargetId(receiverId, userId);

        //2.1 更新接收者会话
        conversation.setLastMessage(chatMessage.getContent());
        conversation.setLastMessageTimestamp(System.currentTimeMillis());
        conversation.setUnreadCount(conversation.getUnreadCount() + 1);
        conversation.setRelationType(currentConversation.getRelationType());

        //2.2 如果是陌生人对话，考虑发起者与被发起者两种情况
        if (currentConversation.getRelationType().equals("STRANGER") && !currentConversation.getFirstMessageSent()) {
            //2.2.1 情况1：第一次发送消息，对方未回复，对方未关注
            currentConversation.setFirstMessageSent(true);
            conversation.setReplied(true);
        }else if(conversation.getRelationType().equals("STRANGER")&& !conversation.getFirstMessageSent()&& conversation.getReplied()){
            //2.2.2 情况2：是陌生人，但是对方给自己打过招呼
            currentConversation.setReplied(true);
        }
        conversationService.saveConversation(currentConversation);
        conversationService.saveConversation(conversation);

        //3.推送ChatListItem和ChatMessage给对方
        ChatListItem chatListItem= ChatListItem.fromConversation(conversation);

        //3.1 ChatListItem一定是要推送的
        if (webSocketMap.containsKey(userId)) {
            webSocketMap.get(userId).sendMessage("CHATLISTITEM",chatListItem);
        }else{
            saveOfflineChatListItem(receiverId, chatListItem);
        }

        //3.2 ChatMessage需要检查对方是不是免打扰了
        if (!conversation.getIsDisturb()) {
            // 如果对方不是免打扰，则推送消息
            pushChatMessageToUser(chatMessage, receiverId,"CHATMESSAGE");
        }
    }
    //endregion


    /**
     * 处理群聊消息
     * @param jsonObject 群聊信息
     */
    private void handleGroupChatMessage(JSONObject jsonObject) {
        // 从前端获取的json对象中获取chatMessage对象
        ChatMessage chatMessage = JSONObject.parseObject(jsonObject.getString("message"), ChatMessage.class);
        if (chatMessage == null || chatMessage.getChatId() == null) return;

        // 保存群聊消息
        chatMessage.setIsGroupChat(true);
        chatService.saveMessage(chatMessage);

        // 查一下所有群成员
        Long groupId = chatMessage.getChatId();
        List<Long> memberIds = groupMemberService.getGroupMemberIds(groupId);

        List<String> mentionedUsers = new ArrayList<>();
        // 检查是否艾特了谁
        String messageContent = chatMessage.getContent();

        // 检查是否艾特所有人
        boolean isMentionAll;
        isMentionAll = messageContent.contains("@所有人");

        // 定义正则表达式匹配 @符号后的昵称部分
        String regex = "@([\\w\\u4e00-\\u9fa5]+)"; // 匹配 @后面跟着的字母、数字或者中文字符

        // 创建一个 Pattern 对象
        Pattern pattern = Pattern.compile(regex);

        // 创建一个 Matcher 对象
        Matcher matcher = pattern.matcher(messageContent);

        // 查找所有匹配的部分
        while (matcher.find()) {
            // 提取出匹配的昵称（第一个捕获组）
            String mentionedUser = matcher.group(1);
            mentionedUsers.add(mentionedUser);
        }

        List<Long> mentionedUserIds;
        if(isMentionAll){
            mentionedUserIds=memberIds;
        }else{
            mentionedUserIds=userService.findByNickNames(mentionedUsers);
        }
        Set<Long> mentionUserIds = new HashSet<>(mentionedUserIds);
        // 获取在线成员
        CopyOnWriteArrayList<WebSocketServer> onlineMembers = groupChatMap.getOrDefault(groupId, new CopyOnWriteArrayList<>());
        Set<Long> onlineUserIds = onlineMembers.stream().map(m -> m.userId).collect(Collectors.toSet());

        List<ChatMessage> chatMessages=new ArrayList<>();
        // 更新群成员的消息信息
        memberIds.stream()
                .filter(memberId -> !memberId.equals(chatMessage.getSender())) // 排除发送者
                .forEach(memberId -> {
                    // 获取群成员信息
                    GroupMember groupMember = groupMemberService.getGroupMember(groupId, memberId);
                    if (groupMember != null) {
                        // 更新群成员的未读消息数和最新消息
                        groupMember.setLastMessage(chatMessage.getContent());
                        groupMember.setLastMessageTimestamp(System.currentTimeMillis());
                        groupMember.setUnreadCount(groupMember.getUnreadCount() + 1);
                        groupMemberService.save(groupMember); // 更新数据库中的群成员信息

                        //为每个用户单独生成一条消息
                        ChatMessage newChatMessage = new ChatMessage();
                        BeanUtils.copyProperties(chatMessage, newChatMessage);
                        newChatMessage.setId(null);
                        newChatMessage.setReceiver(memberId);
                        if(isMentionAll){
                            newChatMessage.setIsMentionAll(true);
                        }else{
                            newChatMessage.setIsMentioned(mentionUserIds.contains(memberId));
                        }
                        //如果设置了屏蔽，就不发消息，消息默认设为已删除
                        if(groupMember.getIsBlocked()){
                            newChatMessage.setReceiverDeleted(true);
                        }
                        chatMessages.add(newChatMessage);

                        // 如果成员在线，则推送消息
                        if (onlineUserIds.contains(memberId)) {
                            onlineMembers.stream()
                                    .filter(m -> m.userId.equals(memberId))
                                    .findFirst()
                                    .ifPresent(m -> {
                                        //如果对方免打扰了，只推送ChatListItem
                                        if(groupMember.getIsDisturb()){
                                            m.sendMessage("CHATLISTITEM", ChatListItem.fromGroupMember(groupMember));
                                        }else if(!groupMember.getIsBlocked()){
                                            //如果不是免打扰也不是屏蔽就正常发送
                                            m.sendMessage("CHATLISTITEM", ChatListItem.fromGroupMember(groupMember));
                                            m.sendMessage("GROUP_CHATMESSAGE", chatMessage);
                                        }
                                        //如果屏蔽了啥也不做
                                    });
                        } else {
                            // 否则将ChatListItem保存为离线消息
                            saveOfflineChatListItem(memberId, ChatListItem.fromGroupMember(groupMember));
                        }
                    }
                });
        chatService.saveAll(chatMessages);
    }

    //region 聊天消息相关处理
    /**
     * 保存ChatListItem为离线消息
     */
    private void saveOfflineChatListItem(Long userId, ChatListItem chatListItem) {
        // 用户不在线，存储离线消息
        //如果有重复，覆盖重复的会话

        String redisKey = "offline_chatlistitem:" + userId;
        List<Object> objects = redisTemplate.opsForList().range(redisKey, 0, -1);

        // 转换为 List<ChatListItem>
        List<ChatListItem> chatListItems = new ArrayList<>();
        if (objects != null) {
            for (Object obj : objects) {
                if (obj instanceof ChatListItem) {
                    chatListItems.add((ChatListItem) obj);
                } else {
                    // 反序列化（如果 Redis 存储的不是 Java 对象，而是 JSON 字符串）
                    chatListItems.add(JSONObject.parseObject(obj.toString(), ChatListItem.class));
                }
            }
        }

        boolean replaced = false;
        for (int i = 0; i < chatListItems.size(); i++) {
            if (chatListItems.get(i).getId().equals(chatListItem.getId())) {
                // 替换旧的会话
                redisTemplate.opsForList().set(redisKey, i, chatListItem);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            // 没找到相同 targetId 的会话，则追加
            redisTemplate.opsForList().rightPush(redisKey, chatListItem);
        }
        log.info("用户 {} 不在线，会话已存储到 Redis", userId);
    }

    /**
     * 推送消息给指定用户
     * @param chatMessage
     * @param userId
     * @param type
     */
    private void pushChatMessageToUser(ChatMessage chatMessage, Long userId,String type) {
        //如果用户离线，上线的时候只需要推送ChatListItem，不需要推送ChatMessage
        WebSocketServer webSocketServer = webSocketMap.get(userId);
        if (webSocketServer != null) {
            webSocketServer.sendMessage(type,chatMessage);
        }
    }
    //endregion

    //region 离线消息处理
    /**
     * 发送离线消息
     */
    private void sendOfflineMessages(Long userId) {
        //聊天离线消息
        String chatKey = "offline:chatlistitem:" + userId;
        processOfflineMessages(chatKey, "CHAT");

        // 系统离线消息
        String systemKey = "offline:system:" + userId;
        processOfflineMessages(systemKey, "SYSTEM");

        // 互动离线消息
        String interactKey = "offline:interact:" + userId;
        processOfflineMessages(interactKey, "INTERACT");
    }

    /**
     * 处理离线消息
     * @param redisKey
     * @param messageType
     */
    private void processOfflineMessages(String redisKey, String messageType) {
        List<Object> messages = redisTemplate.opsForList().range(redisKey, 0, -1);
        if (messages != null && !messages.isEmpty()) {
            messages.forEach(msg -> sendMessage(messageType, msg));
            redisTemplate.delete(redisKey);
            log.info("已推送离线消息，类型：{}，用户：{}", messageType, userId);
        }
    }
    //endregion


    /**
     * 发送消息
     * @param type
     * @param data
     */
    public void sendMessage(String type, Object data) {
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
     * 发送系统消息
     * @param userId
     * @param message
     */
    public static void sendSyetemMessage(Long userId, SystemMessage message) {
        if(webSocketMap.containsKey(userId)){
            WebSocketServer webSocketServer = webSocketMap.get(userId);
            webSocketServer.sendMessage("SYSTEM",message);
        }else{
            String redisKey = "offline_system:" + userId;
            redisTemplate.opsForList().rightPush(redisKey, message);
            log.info("用户 {} 不在线，系统消息已存储到 Redis", userId);
        }
    }

    /**
     * 发送互动消息
     * @param userId
     * @param message
     */
    public static void sendInteractMessage(Long userId, InteractMessage message) {
        if(webSocketMap.containsKey(userId)){
            WebSocketServer webSocketServer = webSocketMap.get(userId);
            webSocketServer.sendMessage("INTERACT",message);
        }else{
            String redisKey = "offline_interact:" + userId;
            redisTemplate.opsForList().rightPush(redisKey,message);
            log.info("用户 {} 不在线，互动消息已存储到 Redis", userId);
        }
    }


    /**
     * 处理撤回消息
     */
    private void handleRecallMessage(JSONObject jsonObject) {
        //拿到要被撤回的消息的ID
        long messageId = Long.parseLong(jsonObject.getString("message"));
        ChatMessage chatMessage = chatService.getMessageById(messageId);
        if (chatMessage == null) return;
        //如果不是自己发的不能撤回
        if (!chatMessage.getSender().equals(userId)) return;

        chatMessage.setIsRecalled(true);
        chatService.saveMessage(chatMessage);

        //推送被撤回的消息   如果离线就不推了
        pushChatMessageToUser(chatMessage, chatMessage.getSender(),"RECALL");
        pushChatMessageToUser(chatMessage, chatMessage.getReceiver(),"RECALL");

        //检查一下撤回的消息是不是最新消息
        Conversation conversation1 = conversationService.findByUserIdAndTargetId(chatMessage.getSender(), chatMessage.getReceiver());
        if(conversation1.getLastMessage().equals(chatMessage.getContent())){
            //String content = chatService.getChatHistory(chatMessage.getSender(), chatMessage.getReceiver()).get(0).getContent();
            conversation1.setLastMessage("你撤回了一天消息");
            conversation1.setLastMessageTimestamp(System.currentTimeMillis());
            //两个用户的会话都要更新
            conversationService.saveConversation(conversation1);
            Conversation conversation2 = conversationService.findByUserIdAndTargetId(chatMessage.getReceiver(), chatMessage.getSender());
            conversation2.setLastMessage("对方撤回了一条消息");
            conversation2.setLastMessageTimestamp(System.currentTimeMillis());
            conversationService.saveConversation(conversation2);

            //推送会话给双方用户
            ChatListItem chatListItem1 = ChatListItem.fromConversation(conversation1);
            ChatListItem chatListItem2 = ChatListItem.fromConversation(conversation2);

            if (webSocketMap.containsKey(userId)) {
                webSocketMap.get(userId).sendMessage("CHATLISTITEM",chatListItem1);
            }else{
                saveOfflineChatListItem(userId, chatListItem1);
            }
            Long receiver = chatMessage.getReceiver();
            if (webSocketMap.containsKey(receiver)) {
                webSocketMap.get(userId).sendMessage("CHATLISTITEM",chatListItem2);
            }else{
                saveOfflineChatListItem(receiver, chatListItem2);
            }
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
            conversation.setLastMessageTimestamp(System.currentTimeMillis());
            ChatListItem chatListItem = ChatListItem.fromConversation(conversation);
            if (webSocketMap.containsKey(userId)) {
                webSocketMap.get(userId).sendMessage("CHATLISTITEM",chatListItem);
            }else{
                saveOfflineChatListItem(userId, chatListItem);
            }
        }
        conversationService.saveConversation(conversation);

    }

    //region 心跳相关
    /**
     * 每隔 10 秒检查一次心跳
     */
    @Scheduled(fixedDelay = 10000)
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
    //endregion
}