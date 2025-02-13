package com.olivia.demotest2.response;

import com.olivia.demotest2.entity.ChatMessage;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class ChatMessageResponse {

    @Schema(description = "未读消息列表")
    private List<ChatMessage> unreadMessages;  // 未读消息列表

    @Schema(description = "自己被艾特的消息列表")
    private List<ChatMessage> mentionedMessages;  // 自己被艾特的消息列表

    @Schema(description = "分页消息列表")
    private List<ChatMessage> pagedMessages;   // 分页消息列表

    @Schema(description = "用户最后一次已读的消息时间戳")
    private Long lastReadTimestamp;        // 用户最后一次已读的消息时间戳
}