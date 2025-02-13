package com.olivia.demotest2.controller;

import com.olivia.demotest2.Service.ConversationService;
import com.olivia.demotest2.entity.ChatListItem;
import com.olivia.demotest2.entity.ChatMessage;
import com.olivia.demotest2.Service.ChatService;
import com.olivia.demotest2.dto.ChatMessageDTO;
import com.olivia.demotest2.entity.Conversation;
import com.olivia.demotest2.entity.Result;
import com.olivia.demotest2.response.ChatMessageResponse;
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

@RestController
@RequestMapping("/api/chat")
@Tag(name = "ChatController", description = "聊天相关接口")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private ConversationService conversationService;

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
                                                          @RequestParam @Parameter(description = "页码") Integer page,
                                                          @RequestParam @Parameter(description = "每页大小")Integer pagesize) {
        Pageable pageable = PageRequest.of(page, pagesize);
        Page<ChatListItem> chatList = chatService.getChatList(userId,pageable);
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
     * @param isLoadUnreadMessages
     * @param page
     * @param pagesize
     * @return
     */
    @GetMapping("/history")
    @Operation(summary = "获取私聊历史聊天记录")
    @ApiResponse(responseCode = "200", description = "成功返回聊天记录",
            content = @Content(mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = ChatMessageResponse.class))))
    public Result<ChatMessageResponse> getChatHistory(@RequestParam @Parameter(description = "用户ID") Long userId,
                                                    @RequestParam @Parameter(description = "对方用户ID") Long contactId,
                                                    @RequestParam @Parameter(description = "是否加载未读消息") Boolean isLoadUnreadMessages,
                                                    @RequestParam @Parameter(description = "页码") Integer page,
                                                    @RequestParam @Parameter(description = "每页大小")Integer pagesize) {
        Pageable pageable = PageRequest.of(page, pagesize);
        ChatMessageResponse history = chatService.getPrivateChatMessages(userId, contactId,pageable, isLoadUnreadMessages);
        return Result.success(history);
    }

    /**
     * 获取群聊聊天记录
     * @param userId
     * @param groupId
     * @param isLoadUnreadMessages
     * @param page
     * @param pagesize
     * @return
     */
    @GetMapping("/group/history")
    @Operation(summary = "获取群聊聊天记录")
    @ApiResponse(responseCode = "200", description = "成功返回聊天记录",
            content = @Content(mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = ChatMessageResponse.class))))
    public Result<ChatMessageResponse> getGroupChatHistory(@RequestParam @Parameter(description = "用户ID") Long userId,
                                                           @RequestParam @Parameter(description = "群聊ID") Long groupId,
                                                           @RequestParam @Parameter(description = "是否加载未读消息") Boolean isLoadUnreadMessages,
                                                           @RequestParam @Parameter(description = "页码") Integer page,
                                                           @RequestParam @Parameter(description = "每页大小")Integer pagesize) {
        Pageable pageable = PageRequest.of(page, pagesize);
        ChatMessageResponse history = chatService.getGroupChatMessages(userId, groupId, pageable, isLoadUnreadMessages);
        return Result.success(history);
    }


//    /**
//     * 发送消息
//     */
//    @PostMapping("/send")
//    public ResponseEntity<?> sendMessage(@RequestBody ChatMessage message) {
//        ChatMessage savedMessage = chatService.sendMessage(message);
//        return ResponseEntity.ok(savedMessage);
//    }

//    /**
//     * 撤回消息
//     */
//    @PostMapping("/recall/{messageId}")
//    public ResponseEntity<?> recallMessage(@PathVariable Long messageId) {
//        chatService.recallMessage(messageId);
//        return ResponseEntity.ok("消息已撤回");
//    }
//
//    /**
//     * 删除消息
//     */
//    @DeleteMapping("/{messageId}")
//    public ResponseEntity<?> deleteMessage(@PathVariable Long messageId, @RequestParam Long userId) {
//        chatService.deleteMessage(messageId, userId);
//        return ResponseEntity.ok("消息已删除");
//    }

}
