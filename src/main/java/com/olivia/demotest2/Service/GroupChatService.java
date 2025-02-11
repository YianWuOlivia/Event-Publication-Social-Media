package com.olivia.demotest2.Service;

import com.olivia.demotest2.repository.GroupChatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
public class GroupChatService {

    @Autowired
    private GroupChatRepository groupChatRepository;


    public Collection<Long> getGroupsCreatedByUser(Long userId) {
        return groupChatRepository.findByOwnerId(userId);
    }
}
