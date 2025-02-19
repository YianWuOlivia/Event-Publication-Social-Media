package com.olivia.demotest2.Service;

import com.olivia.demotest2.Exception.BaseException;
import com.olivia.demotest2.entity.Conversation;
import com.olivia.demotest2.entity.User;
import com.olivia.demotest2.repository.ConversationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ConversationService {

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private FollowService followService;

    @Autowired
    private ActivityRegistrationService activityRegistrationService;

    public List<Conversation> getConversationList(Long userId) {
        //根据用户id 查询会话列表，根据最后一次消息的时间排序
        if (userId == null) {
            throw new BaseException("用户id不能为空");
        }
        return conversationRepository.findByUserIdAndDeletedFalseOrderByLastMessageTimestampDesc(userId);
    }

    public Conversation getConversationById(Long conversationId) {
        return conversationRepository.findById(conversationId).orElse(null);
    }

    public void saveConversation(Conversation conversation) {
        conversationRepository.save(conversation);
    }

    public Conversation createConversation(Long userId, Long contactId) {
        //查询被发起对话的用户
        Optional<User> userById = userService.getUserById(contactId);
        if (!userById.isPresent()) {
            throw new BaseException("用户不存在");
        }
        Conversation byUserIdAndTargetId = conversationRepository.findByUserIdAndTargetId(userId, contactId);
        if(byUserIdAndTargetId != null){
            return byUserIdAndTargetId;
        }
        Conversation conversation = new Conversation();
        conversation.setUserId(userId);
        conversation.setTargetId(contactId);
        conversation.setTargetName(userById.get().getNickname());
        conversation.setTargetAvatar(userById.get().getAvatarUrl());
        conversation.setType("PRIVATE");
        conversation.setLastMessage("");
        conversation.setLastMessageTimestamp(null);
        conversation.setUnreadCount(0);
        conversation.setDeleted(false);
        return conversationRepository.save(conversation);
    }

    //根据userId和targetId查询会话
    public Conversation findByUserIdAndTargetId(Long userId, Long targetId) {
        // 查询会话，如果不存在则创建新的会话
        Conversation conversation = conversationRepository.findByUserIdAndTargetId(userId, targetId);

        if (conversation == null) {
            // 会话不存在，创建一个新的会话
            User user = userService.getUserById(userId).orElseThrow(() -> new BaseException("用户不存在"));
            User targetUser = userService.getUserById(targetId).orElseThrow(() -> new BaseException("目标用户不存在"));
            conversation = new Conversation();
            conversation.setUserId(userId);
            conversation.setTargetId(targetId);
            conversation.setTargetName(targetUser.getNickname());
            conversation.setTargetAvatar(targetUser.getAvatarUrl());
            conversation.setType("PRIVATE");
            conversation.setLastMessage("");
            conversation.setLastMessageTimestamp(null);
            conversation.setUnreadCount(0);
            conversation.setDeleted(false);
            conversation.setCreatedTimestamp(System.currentTimeMillis());
            conversation.setRelationType(followService.areMutualFriends(userId,targetId) ? "FRIEND" : "STRANGER");

            //检查一下是不是好友会话
            if(followService.areMutualFriends(userId, targetId)){
                conversation.setRelationType("FRIEND");
            }else{
                conversation.setRelationType("STRANGER");
            }

            //检查一下是不是向活动发起者发起的会话
            if(activityRegistrationService.activityRelation(userId, targetId)){
                conversation.setIsActivityContact(true);
            }
            // 保存到数据库
            conversation = conversationRepository.save(conversation);
        }

        return conversation;
    }

    public Conversation findById(Long id) {
        return conversationRepository.findById(id).orElse(null);
    }

    public void save(Conversation conversation) {
        conversationRepository.save(conversation);
    }

    public void clearUnreadCount(Long currentId) {
        List<Conversation> conversations = conversationRepository.findByUserIdAndDeletedFalseOrderByLastMessageTimestampDesc(currentId);
        for (Conversation conversation : conversations) {
            conversation.setUnreadCount(0);
            conversationRepository.save(conversation);
        }
    }
}
