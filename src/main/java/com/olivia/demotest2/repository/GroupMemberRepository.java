package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.GroupMember;
import com.olivia.demotest2.entity.GroupChat;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {
    void deleteByUserIdAndGroupChat(Long userId, GroupChat groupChat);

    void deleteByGroupChat(GroupChat groupChat);


    // 通过 userId 查询该用户加入的所有群聊 ID
    @Query("SELECT gm.groupChat.id FROM GroupMember gm WHERE gm.userId = :userId")
    List<Long> findGroupChatIdsByUserId(Long userId);

    @Query("SELECT gm.userId FROM GroupMember gm WHERE gm.groupChat.id = :groupId")
    List<Long> findUserIdsByGroupChatId(@Param("groupId") Long groupId);

    Page<GroupMember> findByUserIdOrderByIsTop(Long userId, Pageable pageable);

    // 使用 Spring Data JPA 方法命名规则，按 groupChatId 和 userId 查找成员
    Optional<GroupMember> findByGroupChatIdAndUserId(Long groupChatId, Long userId);

    GroupMember findByUserIdAndGroupChatId(Long userId, Long groupId);

    Page<GroupMember> findByGroupChatIdAndNicknameContaining(Long groupId, String keyword, Pageable pageable);

    List<GroupMember> findByGroupChat(GroupChat groupChat);

    List<GroupMember> findByUserIdAndDeletedFalse(Long currentId);
}
