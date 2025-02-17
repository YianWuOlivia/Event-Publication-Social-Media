package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.Conversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {


    //根据用户id查找没有被删除的会话
    List<Conversation> findByUserIdAndDeletedFalseOrderByLastMessageTimestampDesc(Long userId);

    //根据用户id和目标id查找会话
    Conversation findByUserIdAndTargetId(Long userId, Long targetId);

    List<Conversation> findByTargetId(Long userId);

    @Query("SELECT c FROM Conversation c WHERE c.userId = :userId AND c.relationType = :relationType AND c.deleted = false " +
            "ORDER BY COALESCE(c.isTop,c.lastMessageTimestamp, c.createdTimestamp) DESC")
    Page<Conversation> findByUserIdAndRelationTypeAndDeletedFalse(Long userId, String relationType, Pageable pageable);
}

