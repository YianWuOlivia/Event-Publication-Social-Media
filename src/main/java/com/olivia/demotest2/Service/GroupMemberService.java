package com.olivia.demotest2.Service;


import com.olivia.demotest2.repository.GroupMemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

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
}
