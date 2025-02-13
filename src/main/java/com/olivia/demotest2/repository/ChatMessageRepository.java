package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.ChatMessage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;


public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    @Query("SELECT m FROM ChatMessage m WHERE " +
            "((m.sender = :userId1 AND m.receiver = :userId2 AND m.senderDeleted = false) OR " +
            "(m.sender = :userId2 AND m.receiver = :userId1 AND m.receiverDeleted = false)) " +
            "AND m.isRecalled = false " +
            "ORDER BY m.timestamp DESC ")
    List<ChatMessage> findChatMessages(Long userId1, Long userId2);

    @Query("SELECT m FROM ChatMessage m WHERE " +
            "((m.sender = :userId1 AND m.receiver = :userId2 AND m.senderDeleted = false) OR " +
            "(m.sender = :userId2 AND m.receiver = :userId1 AND m.receiverDeleted = false)) " +
            "AND m.isRecalled = false " +
            "AND (:lastReadTimestamp IS NULL OR m.timestamp > :lastReadTimestamp) " +
            "ORDER BY m.timestamp DESC ")
    List<ChatMessage> findUnreadMessages(Long userId1, Long userId2, Long lastReadTimestamp);


    @Query("SELECT m FROM ChatMessage m WHERE " +
            "((m.sender = :userId1 AND m.receiver = :userId2 AND m.senderDeleted = false) OR " +
            "(m.sender = :userId2 AND m.receiver = :userId1 AND m.receiverDeleted = false)) " +
            "AND m.isRecalled = false " +
            "ORDER BY m.timestamp DESC ")
    List<ChatMessage> findPagedChatMessages(Long userId, Long contactId, Pageable pageable);

    @Query("SELECT m FROM ChatMessage m WHERE " +
            "m.isGroupChat = true " +
            "and  m.chatId = :groupId " +
            "and m.receiver = :userId " +
            "AND m.isRecalled = false " +
            "AND (:lastReadTimestamp IS NULL OR m.timestamp > :lastReadTimestamp) " +
            "ORDER BY m.timestamp DESC ")
    List<ChatMessage> findUnreadGroupMessages(Long userId, Long groupId, Long lastReadTimestamp);

    @Query("SELECT m FROM ChatMessage m WHERE " +
            "m.isGroupChat = true " +
            "AND m.chatId = :groupId " +
            "AND ((m.sender = :userId AND m.senderDeleted = false) OR " +
            "(m.receiver = :userId AND m.receiverDeleted = false)) " +
            "AND m.isRecalled = false " +
            "ORDER BY m.timestamp DESC ")
    List<ChatMessage> findPagedGroupChatMessages(Long userId, Long groupId, Pageable pageable);

}

