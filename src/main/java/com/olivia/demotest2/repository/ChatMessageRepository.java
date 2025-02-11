package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    @Query("SELECT m FROM ChatMessage m WHERE " +
            "((m.sender = :userId1 AND m.receiver = :userId2 AND m.senderDeleted = false) OR " +
            "(m.sender = :userId2 AND m.receiver = :userId1 AND m.receiverDeleted = false)) " +
            "AND m.isRecalled = false " +
            "ORDER BY m.createdAt ASC")
    List<ChatMessage> findChatMessages(Long userId1, Long userId2);
}

