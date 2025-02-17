package com.olivia.demotest2.Service;

import com.olivia.demotest2.common.BaseContext;
import com.olivia.demotest2.entity.GroupChat;
import com.olivia.demotest2.entity.GroupMember;
import com.olivia.demotest2.repository.GroupChatRepository;
import com.olivia.demotest2.response.GroupChatInfoResponse;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class GroupChatService {

    @Autowired
    private GroupChatRepository groupChatRepository;

    @Autowired
    private GroupMemberService groupMemberService;


    public Collection<Long> getGroupsCreatedByUser(Long userId) {
        return groupChatRepository.findByOwnerId(userId);
    }

    public GroupChat editGroupInfo(GroupChat groupChat) {
        //编辑群名称、群头像、群公告
        if(!Objects.equals(BaseContext.getCurrentId(), groupChat.getOwnerId())){
            throw new RuntimeException("只有群主才能编辑群资料");
        }
        return groupChatRepository.save(groupChat);
    }

    public GroupChatInfoResponse getGroupChatInfoByUser(Long groupId) {
        Long currentId = BaseContext.getCurrentId();
        GroupMember groupMember = groupMemberService.findByUserIdAndGroupChatId(currentId, groupId);
        Optional<GroupChat> groupChat = groupChatRepository.findById(groupId);
        if (groupChat.isPresent()) {
            GroupChatInfoResponse response = new GroupChatInfoResponse();
            BeanUtils.copyProperties(groupChat.get(), response);
            BeanUtils.copyProperties(groupMember, response);
            return response;
        }else throw new RuntimeException("群聊不存在");
    }
}
