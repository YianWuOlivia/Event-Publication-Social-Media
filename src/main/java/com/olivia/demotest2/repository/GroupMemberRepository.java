package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.GroupMember;
import com.olivia.demotest2.entity.GroupChat;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {
    void deleteByUserIdAndGroupChat(Long userId, GroupChat groupChat);

    void deleteByGroupChat(GroupChat groupChat);


    // 通过 userId 查询该用户加入的所有群聊 ID
    @Query("SELECT gm.groupChat.id FROM GroupMember gm WHERE gm.userId = :userId")
    List<Long> findGroupChatIdsByUserId(Long userId);

    @Query("SELECT gm.userId FROM GroupMember gm WHERE gm.groupChat.id = :groupId")
    List<Long> findUserIdsByGroupChatId(@Param("groupId") Long groupId);
}
