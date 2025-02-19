package com.olivia.demotest2.Service;


import com.olivia.demotest2.entity.GroupChat;
import com.olivia.demotest2.entity.GroupMember;
import com.olivia.demotest2.repository.GroupMemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GroupMemberService {

    @Autowired
    private GroupMemberRepository groupMemberRepository;

    public List<Long> getUserGroups(Long userId) {
        return groupMemberRepository.findGroupChatIdsByUserId(userId);
    }

    public List<Long> getGroupMemberIds(Long groupId) {
        return groupMemberRepository.findUserIdsByGroupChatId(groupId);
    }

    public GroupMember getGroupMember(Long groupId, Long memberId) {
        // 查找指定群聊和用户的群成员
        Optional<GroupMember> optionalGroupMember = groupMemberRepository.findByGroupChatIdAndUserId(groupId, memberId);

        // 如果找到，返回群成员；如果没有找到，返回 null
        return optionalGroupMember.orElse(null);
    }

    public void save(GroupMember groupMember) {
        groupMemberRepository.save(groupMember);
    }

    public GroupMember findById(Long id) {
        return groupMemberRepository.findById(id).orElse(null);
    }

    public GroupMember findByUserIdAndGroupChatId(Long currentId, Long groupId) {
        return groupMemberRepository.findByUserIdAndGroupChatId(currentId, groupId);
    }

    public Page<GroupMember> getGroupMemberList(Long groupId, Integer pageNum, Integer pageSize, String keyword) {
        return groupMemberRepository.findByGroupChatIdAndNicknameContaining(groupId, keyword, Pageable.ofSize(pageSize).withPage(pageNum));
    }

    public void deleteByGroupChat(GroupChat groupChat) {
        groupMemberRepository.deleteByGroupChat(groupChat);
    }

    public void clearUnreadCount(Long currentId) {
        List<GroupMember> groupMembers = groupMemberRepository.findByUserIdAndDeletedFalse(currentId);
        for (GroupMember groupMember : groupMembers) {
            groupMember.setUnreadCount(0);
            groupMemberRepository.save(groupMember);
        }
    }
}
