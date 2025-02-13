package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.ChatListItem;
import com.olivia.demotest2.entity.ChatMessage;
import com.olivia.demotest2.entity.Conversation;
import com.olivia.demotest2.entity.GroupMember;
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

    public ChatMessageResponse getPrivateChatMessages(Long userId, Long contactId, Pageable pageable, boolean isLoadUnreadMessages) {
        ChatMessageResponse response = new ChatMessageResponse();

        // 1. 获取用户最后已读消息时间戳
        Conversation conversation = conversationRepository.findByUserIdAndTargetId(userId,contactId);
        Long lastReadTimestamp = conversation != null ? conversation.getLastReadTimestamp() : 0;

        // 2. 如果需要加载未读消息
        if (isLoadUnreadMessages) {
            // 获取从最后已读消息开始的所有未读消息
            List<ChatMessage> unreadMessages = chatMessageRepository.findUnreadMessages(userId,contactId, lastReadTimestamp);

            response.setUnreadMessages(unreadMessages);

            // 更新已读时间戳为当前时间
            conversation.setLastReadTimestamp(System.currentTimeMillis());
            conversation.setUnreadCount(0);
            conversationRepository.save(conversation);
        }

        // 3. 获取分页消息
        List<ChatMessage> pagedMessages = chatMessageRepository.findPagedChatMessages(userId,contactId, pageable);

        response.setPagedMessages(pagedMessages);

        // 4. 返回结果
        return response;
    }

    public ChatMessageResponse getGroupChatMessages(Long userId, Long groupId, Pageable pageable, boolean isLoadUnreadMessages) {
        ChatMessageResponse response = new ChatMessageResponse();

        // 1. 获取用户最后已读消息时间戳
        GroupMember groupMember = groupMemberRepository.findByUserIdAndGroupChatId(userId, groupId);
        Long lastReadTimestamp = groupMember != null ? groupMember.getLastReadTimestamp() : 0;

        // 2. 如果需要加载未读消息
        if (isLoadUnreadMessages) {
            // 获取从最后已读消息开始的所有未读消息
            List<ChatMessage> unreadMessages = chatMessageRepository.findUnreadGroupMessages(userId, groupId, lastReadTimestamp);

            response.setUnreadMessages(unreadMessages);

            // 更新已读时间戳为当前时间
            if (groupMember != null) {
                groupMember.setLastReadTimestamp(System.currentTimeMillis());
                groupMemberRepository.save(groupMember);
            }
        }

        // 3. 获取分页消息
        List<ChatMessage> pagedMessages = chatMessageRepository.findPagedGroupChatMessages(userId, groupId, pageable);
        response.setPagedMessages(pagedMessages);

        // 4. 返回结果
        return response;
    }

    public Page<ChatListItem> getChatList(Long userId,Pageable pageable) {
        // 获取私聊
        Page<Conversation> pagedConversations = conversationRepository.findByUserId(userId,pageable);
        List<Conversation> conversations = pagedConversations.getContent();
        int conversationsTotalPages = pagedConversations.getTotalPages();

        // 获取群聊
        Page<GroupMember> pagedGroupMembers = groupMemberRepository.findByUserId(userId,pageable);
        List<GroupMember> groupMembers = pagedGroupMembers.getContent();
        int groupMembersTotalPages = pagedGroupMembers.getTotalPages();

        // 合并私聊和群聊，转换成统一的 ChatListItem 列表
        List<ChatListItem> chatList = conversations.stream()
                .map(ChatListItem::fromConversation)
                .collect(Collectors.toList());

        chatList.addAll(groupMembers.stream()
                .map(ChatListItem::fromGroupMember)
                .collect(Collectors.toList()));

        // 按照 lastMessageTimestamp 排序，最新的消息排在前面
        chatList.sort((item1, item2) -> Long.compare(item2.getLastMessageTimestamp(), item1.getLastMessageTimestamp()));

        Page<ChatListItem> chatListPage = new PageImpl<>(chatList, pageable, conversationsTotalPages + groupMembersTotalPages);
        return chatListPage;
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


}
