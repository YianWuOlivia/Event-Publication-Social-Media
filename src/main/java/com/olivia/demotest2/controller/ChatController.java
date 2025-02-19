package com.olivia.demotest2.controller;

import com.olivia.demotest2.Service.ConversationService;
import com.olivia.demotest2.Service.GroupChatService;
import com.olivia.demotest2.Service.GroupMemberService;
import com.olivia.demotest2.common.BaseContext;
import com.olivia.demotest2.entity.*;
import com.olivia.demotest2.Service.ChatService;
import com.olivia.demotest2.dto.ChatMessageDTO;
import com.olivia.demotest2.response.ChatMessageResponse;
import com.olivia.demotest2.response.GroupChatInfoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/chat")
@Tag(name = "ChatController", description = "聊天相关接口")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private ConversationService conversationService;

    @Autowired
    private GroupMemberService groupMemberService;

    @Autowired
    private GroupChatService groupChatService;

    /**
     * 获取会话列表
     * @param userId
     * @return
     */
    @GetMapping("/conversation/list")
    @Operation(summary = "获取会话列表")
    @ApiResponse(responseCode = "200", description = "成功返回会话列表",
            content = @Content(mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = ChatListItem.class))))
    public Result<Page<ChatListItem>> getConversationList(@RequestParam @Parameter(description = "用户ID") Long userId,
                                                          @RequestParam @Parameter(description = "STRANGER or FRIEND") String relationType,
                                                          @RequestParam @Parameter(description = "页码") Integer page,
                                                          @RequestParam @Parameter(description = "每页大小")Integer pagesize) {
        Pageable pageable = PageRequest.of(page, pagesize);
        Page<ChatListItem> chatList = chatService.getChatList(userId,relationType,pageable);
        return Result.success(chatList);
    }

    /**
     * 创建会话
     * @param userId
     * @param contactId
     * @return
     */
    @PostMapping("/conversation")
    @Operation(summary = "创建会话")
    @ApiResponse(responseCode = "200", description = "成功返回创建的会话",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Conversation.class)))
    public Result<Conversation> createConversation(@RequestParam @Parameter(description = "当前用户id") Long userId, @RequestParam @Parameter(description = "对方用户id")Long contactId) {
        Conversation conversation = conversationService.findByUserIdAndTargetId(userId, contactId);
        return Result.success(conversation);
    }


    /**
     * 获取私聊历史聊天记录
     * @param userId
     * @param contactId
     * @param isFirstEnter
     * @param scrollDirection
     * @param cursor
     * @return
     */
    @GetMapping("/history")
    @Operation(summary = "获取私聊历史聊天记录")
    @ApiResponse(responseCode = "200", description = "成功返回聊天记录",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ChatMessageResponse.class)))
    public Result<ChatMessageResponse> getChatHistory(@RequestParam @Parameter(description = "用户ID") Long userId,
                                                    @RequestParam @Parameter(description = "对方用户ID") Long contactId,
                                                      @RequestParam @Parameter(description = "是否第一次进入会话窗口") Boolean isFirstEnter,
                                                      @RequestParam @Parameter(description = "滑动方向，UP/DOWN")String scrollDirection,
                                                      @RequestParam @Parameter(description = "消息id，上划就是最上一条消息的id，下滑就是最后一条") Long cursor) {
        ChatMessageResponse history = chatService.getPrivateChatMessages(userId, contactId,scrollDirection,isFirstEnter,cursor);
        return Result.success(history);
    }

    /**
     * 获取群聊聊天记录
     * @param userId
     * @param groupId
     * @param isFirstEnter
     * @param scrollDirection
     * @param cursor
     * @return
     */
    @GetMapping("/group/history")
    @Operation(summary = "获取群聊聊天记录")
    @ApiResponse(responseCode = "200", description = "成功返回聊天记录",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ChatMessageResponse.class)))
    public Result<ChatMessageResponse> getGroupChatHistory(@RequestParam @Parameter(description = "用户ID") Long userId,
                                                           @RequestParam @Parameter(description = "群聊ID") Long groupId,
                                                           @RequestParam @Parameter(description = "是否第一次进入会话窗口") Boolean isFirstEnter,
                                                           @RequestParam @Parameter(description = "滑动方向，UP/DOWN")String scrollDirection,
                                                           @RequestParam @Parameter(description = "消息id，上划就是最上一条消息的id，下滑就是最后一条") Long cursor) {
        ChatMessageResponse history = chatService.getGroupChatMessages(userId, groupId,scrollDirection,isFirstEnter,cursor);
        return Result.success(history);
    }

    /**
     * 根据关键词模糊查询历史聊天记录
     * @param userId
     * @param targetId
     * @param keyword
     * @return
     */
    @GetMapping("/search")
    @Operation(summary = "根据关键词模糊查询历史聊天记录")
    @ApiResponse(responseCode = "200", description = "成功返回聊天记录",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ChatMessageResponse.class)))
    public Result<List<ChatMessage>> searchHistory(@RequestParam @Parameter(description = "用户ID") Long userId,
                                                    @RequestParam @Parameter(description = "对方用户ID或者群聊ID") Long targetId,
                                                    @RequestParam @Parameter(description = "关键词") String keyword
                                                     ){
        return chatService.searchHistory(userId,targetId,keyword);

    }

    /**
     * 把会话或群聊置顶
     * @param id
     * @param isTop
     * @param type
     * @return
     */
    @PostMapping("/top")
    @Operation(summary = "把会话或群聊置顶")
    @ApiResponse(responseCode = "200", description = "成功返回置顶的会话或群聊",
            content = @Content(mediaType = "application/json"))
    public Result topConversation(@RequestParam @Parameter(description = "私聊或群聊的会话id") Long id,
                                                @RequestParam @Parameter(description = "置顶状态") Boolean isTop,
                                                @RequestParam @Parameter(description = "PRIVATE OR GROUP") String type) {
        if("PRIVATE".equals(type)){
            Conversation conversation = conversationService.findById(id);
            if(conversation!=null){
                conversation.setIsTop(isTop);
                conversationService.save(conversation);
                return Result.success(conversation);
            }else{
                return Result.error("会话不存在");
            }
        } else if ("GROUP".equals(type)) {
            GroupMember groupMember = groupMemberService.findById(id);
            if(groupMember!=null){
                groupMember.setIsTop(isTop);
                groupMemberService.save(groupMember);
                return Result.success(groupMember);
            }else{
                return Result.error("会话不存在");
            }
        }
        return Result.error("类型错误");
    }

    /**
     * 群主编辑群资料
     * @param groupChat
     * @return
     */
    @PostMapping("/edit/group")
    @Operation(summary = "群主编辑群资料")
    @ApiResponse(responseCode = "200", description = "成功返回群资料",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = GroupChat.class)))
    public Result<GroupChat> editGroupInfo(@RequestParam @Parameter(description = "群聊")GroupChat groupChat) {
        GroupChat updatedGroupChat = groupChatService.editGroupInfo(groupChat);
        return Result.success(updatedGroupChat);
    }

    /**
     * 展示群资料
     * @param groupId
     * @return
     */
    @GetMapping("/group/info")
    @Operation(summary = "展示群资料")
    @ApiResponse(responseCode = "200", description = "成功返回群资料",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = GroupChat.class)))
    public Result<GroupChatInfoResponse> getGroupInfo(@RequestParam @Parameter(description = "群聊ID") Long groupId) {
        GroupChatInfoResponse response = groupChatService.getGroupChatInfoByUser(groupId);
        return Result.success(response);
    }

    /**
     * 设置群聊备注
     * @param groupId
     * @param groupRemark
     * @return
     */
    @PostMapping("/group/remark")
    @Operation(summary = "设置群聊备注")
    @ApiResponse(responseCode = "200", description = "成功返回群聊备注",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = GroupMember.class)))
    public Result<GroupMember> setGroupRemark(@RequestParam @Parameter(description = "群聊ID") Long groupId,
                                           @RequestParam @Parameter(description = "群聊备注") String groupRemark) {
        GroupMember groupMember = groupMemberService.findByUserIdAndGroupChatId(BaseContext.getCurrentId(), groupId);
        groupMember.setGroupRemark(groupRemark);
        groupMemberService.save(groupMember);
        return Result.success(groupMember);
    }

    /**
     * 设置本群昵称
     * @param groupId
     * @param nickname
     * @return
     */
    @PostMapping("/group/nickname")
    @Operation(summary = "设置本群昵称")
    @ApiResponse(responseCode = "200", description = "成功返回群聊备注",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = GroupMember.class)))
    public Result<GroupMember> setGroupNickname(@RequestParam @Parameter(description = "群聊ID") Long groupId,
                                           @RequestParam @Parameter(description = "群聊备注") String nickname) {
        GroupMember groupMember = groupMemberService.findByUserIdAndGroupChatId(BaseContext.getCurrentId(), groupId);
        groupMember.setNickname(nickname);
        groupMemberService.save(groupMember);
        return Result.success(groupMember);
    }

    /**
     * 分页搜索查询所有群成员列表以及总数
     * @param groupId
     * @param pageNum
     * @param pageSize
     * @param keyword
     * @return
     */
    @GetMapping("/group/member/list")
    @Operation(summary = "分页搜索查询所有群成员列表以及总数")
    @ApiResponse(responseCode = "200", description = "成功返回群成员列表以及总数",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = GroupMember.class)))
    public Result<Page<GroupMember>> getGroupMemberList(@RequestParam @Parameter(description = "群聊ID") Long groupId,
                                                       @RequestParam @Parameter(description = "分页页码") Integer pageNum,
                                                       @RequestParam @Parameter(description = "分页大小") Integer pageSize,
                                                       @RequestParam(required = false) @Parameter(description = "搜索关键词") String keyword) {
        Page<GroupMember> groupMemberPage = groupMemberService.getGroupMemberList(groupId, pageNum, pageSize, keyword);
        return Result.success(groupMemberPage);
    }

    //删除群聊的历史聊天记录
    @PostMapping("/group/delete/history")
    @Operation(summary = "删除群聊的历史聊天记录")
    @ApiResponse(responseCode = "200", description = "成功返回群聊备注",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = GroupMember.class)))
    public Result<String> deleteGroupHistory(@RequestParam @Parameter(description = "群聊ID") Long groupId) {
        List<ChatMessage> chatMessages = chatService.getChatHistory(groupId, BaseContext.getCurrentId());
        CompletableFuture.runAsync(() -> {
            for (ChatMessage chatMessage : chatMessages) {
                if(chatMessage.getSender().equals(BaseContext.getCurrentId())){
                    chatMessage.setSenderDeleted(true);
                }else if(chatMessage.getReceiver().equals(BaseContext.getCurrentId())) {
                    chatMessage.setReceiverDeleted(true);
                }
                chatService.saveMessage(chatMessage);
            }
        });
        return Result.success("删除成功");
    }


    /**
     * 一键清除未读消息红点
     */
    @PostMapping("/clear/unread")
    @Operation(summary = "一键清除未读消息红点")
    public void clearUnreadCount() {
        conversationService.clearUnreadCount(BaseContext.getCurrentId());
        groupMemberService.clearUnreadCount(BaseContext.getCurrentId());
    }

    /**
     * 私聊开启或关闭免打扰
     * @param conversationId
     * @param isDisturb
     * @return
     */
    @PostMapping("/private/disturb")
    @Operation(summary = "设置私聊为免打扰")
    public Result<String> setPrivateDisturb(@RequestParam @Parameter(description = "会话ID") Long conversationId,
                                            @RequestParam @Parameter(description = "是否免打扰")Boolean isDisturb) {
        Conversation conversation = conversationService.findById(conversationId);
        conversation.setIsDisturb(isDisturb);
        conversationService.saveConversation(conversation);
        return Result.success("设置成功");
    }


    /**
     * 群聊开启或关闭免打扰
     * @param groupMemberId
     * @param isDisturb
     * @return
     */
    @PostMapping("/group/disturb")
    @Operation(summary = "设置群聊为免打扰")
    public Result<String> setGroupDisturb(@RequestParam @Parameter(description = "群聊ID") Long groupMemberId,
                                          @RequestParam @Parameter(description = "是否免打扰")Boolean isDisturb) {
        GroupMember groupMember = groupMemberService.findById(groupMemberId);
        groupMember.setIsDisturb(isDisturb);
        groupMemberService.save(groupMember);
        return Result.success("设置成功");
    }

    /**
     * 设置群聊打开或关闭屏蔽
     * @param groupMemberId
     * @param isBlocked
     * @return
     */
    @PostMapping("/group/block")
    @Operation(summary = "设置群聊为屏蔽")
    public Result<String> setGroupBlock(@RequestParam @Parameter(description = "群聊ID") Long groupMemberId,
                                        @RequestParam @Parameter(description = "是否屏蔽")Boolean isBlocked) {
        GroupMember groupMember = groupMemberService.findById(groupMemberId);
        groupMember.setIsBlocked(isBlocked);
        groupMemberService.save(groupMember);
        return Result.success("设置成功");
    }

}
