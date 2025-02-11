package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.GroupChat;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface GroupChatRepository extends JpaRepository<GroupChat, Long> {
    GroupChat findByActivityId(Long activityId);

    @Query("SELECT gc.id FROM GroupChat gc WHERE gc.ownerId = :userId")
    Collection<Long> findByOwnerId(@Param("userId") Long userId);
}
