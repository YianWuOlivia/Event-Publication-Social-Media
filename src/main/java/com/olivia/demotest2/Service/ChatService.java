package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.*;
import com.olivia.demotest2.repository.ChatMessageRepository;
import com.olivia.demotest2.repository.ConversationRepository;
import com.olivia.demotest2.repository.GroupMemberRepository;
import com.olivia.demotest2.response.ChatMessageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private GroupMemberRepository groupMemberRepository;

    /**
     * 获取历史聊天记录
     */
    public List<ChatMessage> getChatHistory(Long userId, Long contactId) {
        // 查询历史记录（假设 sender 和 receiver 都匹配）
        List<ChatMessage> messages = chatMessageRepository.findChatMessages(userId, contactId);

        return messages;
    }

    public ChatMessageResponse getPrivateChatMessages(Long userId, Long contactId, String scrollDirection,boolean isFirstEnter,Long cursor) {
        ChatMessageResponse response = new ChatMessageResponse();

        // 1. 获取用户最后已读消息时间戳
        Conversation conversation = conversationRepository.findByUserIdAndTargetId(userId,contactId);
        Long lastReadTimestamp;
        if(conversation != null && conversation.getLastReadTimestamp() != null){
            lastReadTimestamp = conversation.getLastReadTimestamp();
        }else{
            lastReadTimestamp = 0L;
        }

        // 2. 如果是第一次进入会话窗口，就尝试获取未读消息
        List<ChatMessage> unreadMessages = null;
        if (isFirstEnter) {
            // 获取从最后已读消息开始的所有未读消息
            unreadMessages = chatMessageRepository.findUnreadMessages(userId,contactId, lastReadTimestamp);

            response.setUnreadMessages(unreadMessages);

            // 更新已读时间戳为当前时间
            conversation.setLastReadTimestamp(System.currentTimeMillis());
            conversation.setUnreadCount(0);
            conversationRepository.save(conversation);
        }

        // 3. 获取分页消息(第一次进入却没有未读消息，或者不是第一次进入
        //如果没有未读消息就需要查询已读的消息
        if(unreadMessages == null || unreadMessages.isEmpty()){
            List<ChatMessage> pagedMessages = List.of();
            //如果是第一次进入
            if(isFirstEnter){
                Pageable pageable = PageRequest.of(0, 20);
                pagedMessages = chatMessageRepository.findPagedChatMessages(userId, contactId, pageable);
            }else {
                //如果不是第一次进入，就会有上划和下划操作
                if (scrollDirection.equals("UP")) {
                    pagedMessages = chatMessageRepository.findPagedChatMessagesBefore(userId, contactId, cursor, 20);
                } else if (scrollDirection.equals("DOWN")) {
                    pagedMessages = chatMessageRepository.findPagedChatMessagesAfter(userId, contactId, cursor, 20);
                }
            }
            response.setPagedMessages(pagedMessages);
        }else{
            //有未读消息，这个时候就需要更新最后一次阅读的消息时间
            conversation.setLastReadTimestamp(unreadMessages.get(0).getTimestamp());
            conversationRepository.save(conversation);
            response.setUnreadMessages(unreadMessages);
        }

        // 4. 返回结果
        return response;
    }

    public ChatMessageResponse getGroupChatMessages(Long userId, Long groupId, String scrollDirection,boolean isFirstEnter,Long cursor) {
        ChatMessageResponse response = new ChatMessageResponse();

        // 1. 获取用户最后已读消息时间戳
        GroupMember groupMember = groupMemberRepository.findByUserIdAndGroupChatId(userId, groupId);
        Long lastReadTimestamp = groupMember != null && groupMember.getLastReadTimestamp() != null ? groupMember.getLastReadTimestamp() : 0;

        // 2. 如果是第一次进入会话窗口，就尝试获取未读消息
        List<ChatMessage> unreadMessages = null;
        if (isFirstEnter) {
            // 获取从最后已读消息开始的所有未读消息
            unreadMessages = chatMessageRepository.findUnreadGroupMessages(userId, groupId, lastReadTimestamp);

            response.setUnreadMessages(unreadMessages);

            // 更新已读时间戳为当前时间
            if (groupMember != null) {
                groupMember.setLastReadTimestamp(System.currentTimeMillis());
                groupMember.setUnreadCount(0);
                groupMemberRepository.save(groupMember);
            }
        }

        // 3. 获取分页消息(第一次进入却没有未读消息，或者不是第一次进入
        //如果没有未读消息就需要查询已读的消息
        if(unreadMessages == null || unreadMessages.isEmpty()){
            List<ChatMessage> pagedMessages = List.of();
            //如果是第一次进入
            if(isFirstEnter){
                Pageable pageable = PageRequest.of(0, 20);
                pagedMessages = chatMessageRepository.findPagedGroupChatMessages(userId, groupId, pageable);
            }else{
                //如果不是第一次进入，就会有上划和下划操作
                if (scrollDirection.equals("UP")) {
                    pagedMessages = chatMessageRepository.findPagedGroupChatMessagesBefore(userId, groupId, cursor, 20);
                } else if (scrollDirection.equals("DOWN")) {
                    pagedMessages = chatMessageRepository.findPagedGroupChatMessagesAfter(userId, groupId, cursor, 20);
                }
            }
            response.setPagedMessages(pagedMessages);
        }else{
            //有未读消息，这个时候就需要更新最后一次阅读的消息时间
            groupMember.setLastReadTimestamp(unreadMessages.get(0).getTimestamp());
            groupMemberRepository.save(groupMember);
            response.setUnreadMessages(unreadMessages);
        }

        // 4. 返回结果
        return response;
    }

    public Page<ChatListItem> getChatList(Long userId,String relationType,Pageable pageable) {
        // 获取私聊
        Page<Conversation> pagedConversations = conversationRepository.findByUserIdAndRelationTypeAndDeletedFalse(userId,relationType,pageable);
        List<Conversation> conversations = pagedConversations.getContent();
        int conversationsTotalPages = pagedConversations.getTotalPages();

        // 获取群聊
        Page<GroupMember> pagedGroupMembers = groupMemberRepository.findByUserIdOrderByIsTop(userId,pageable);
        List<GroupMember> groupMembers = pagedGroupMembers.getContent();
        int groupMembersTotalPages = pagedGroupMembers.getTotalPages();

        // 合并私聊和群聊，转换成统一的 ChatListItem 列表
        List<ChatListItem> chatList = conversations.stream()
                .map(ChatListItem::fromConversation)
                .collect(Collectors.toList());

        chatList.addAll(groupMembers.stream()
                .map(ChatListItem::fromGroupMember)
                .toList());

        // 按照 isTop 字段和时间戳排序，置顶的在最前面，非置顶的按时间戳排序
        chatList.sort((item1, item2) -> {
                    // 首先按 isTop 排序，置顶的排在最前面
                    int topComparison = Boolean.compare(item2.getIsTop(), item1.getIsTop());
                    if (topComparison != 0) {
                        return topComparison;
                    }

                    // 如果 isTop 相同，按照 lastMessageTimestamp 排序
                    Long timestamp1 = item1.getLastMessageTimestamp();
                    Long timestamp2 = item2.getLastMessageTimestamp();

                    // 如果 lastMessageTimestamp 为空，使用 createdTimestamp 进行排序
                    if (timestamp1 == null && timestamp2 == null) {
                        return Long.compare(item2.getCreatedTimestamp(), item1.getCreatedTimestamp());
                    } else if (timestamp1 == null) {
                        return 1; // item1 的 lastMessageTimestamp 为空，排在后面
                    } else if (timestamp2 == null) {
                        return -1; // item2 的 lastMessageTimestamp 为空，排在后面
                    } else {
                        return Long.compare(timestamp2, timestamp1); // 正常的时间戳排序
                    }
                });

        return new PageImpl<>(chatList, pageable, conversationsTotalPages + groupMembersTotalPages);
    }

    /**
     * 根据消息id获取消息
     */
    public ChatMessage getMessageById(Long messageId) {
        return chatMessageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("消息未找到"));
    }

    /**
     * 发送消息
     */
    public ChatMessage saveMessage(ChatMessage message) {
        return chatMessageRepository.save(message);
    }

    /**
     * 撤回消息
     */
    public void recallMessage(Long messageId) {
        ChatMessage message = chatMessageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("消息未找到"));
        message.setIsRecalled(true);
        message.setContent("此消息已被撤回");
        chatMessageRepository.save(message);
    }

    /**
     * 删除消息
     */
    public void deleteMessage(Long messageId, Long userId) {
        ChatMessage message = chatMessageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("消息未找到"));
        if (message.getSender().equals(userId)) {
            message.setSenderDeleted(true);
        } else if (message.getReceiver().equals(userId)) {
            message.setReceiverDeleted(true);
        }
        chatMessageRepository.save(message);
    }

    public void saveAll(List<ChatMessage> chatMessages) {
        chatMessageRepository.saveAll(chatMessages);
    }


    public Result<List<ChatMessage>> searchHistory(Long userId, Long targetId, String keyword) {
        return chatMessageRepository.searchHistory(userId, targetId, keyword);
    }
}
