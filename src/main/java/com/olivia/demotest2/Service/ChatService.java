package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.ChatMessage;
import com.olivia.demotest2.dto.ChatMessageDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    /**
     * 获取历史聊天记录
     */
    public List<ChatMessage> getChatHistory(Long userId, Long contactId) {
        // 查询历史记录（假设 sender 和 receiver 都匹配）
        List<ChatMessage> messages = chatMessageRepository.findChatMessages(userId, contactId);

        return messages;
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

}
