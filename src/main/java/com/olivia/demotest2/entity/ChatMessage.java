package com.olivia.demotest2.entity;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@Table(name = "chat_messages")
@Schema(description = "聊天消息实体类")
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "消息ID", example = "1")
    private Long id;

    @Column(name = "sender_id", nullable = false)
    @Schema(description = "发送者ID", example = "1")
    private Long sender;

    @Column(name = "receiver_id", nullable = false)
    @Schema(description = "接收者ID", example = "2")
    private Long receiver;

    @Column(name = "content", nullable = false)
    @Schema(description = "消息内容", example = "你好，我是小明。")
    private String content;

//    @Column(name = "conversation_id", nullable = false)
//    @Schema(description = "发起者会话ID", example = "1")
//    private Long conversationId;

    @Column(name = "is_recalled")
    @Schema(description = "消息是否被撤回", example = "false")
    private Boolean isRecalled = false;

    @Column(name = "sender_deleted")
    @Schema(description = "发送者是否删除", example = "false")
    private Boolean senderDeleted = false;   // 发送者是否删除

    @Column(name = "receiver_deleted")
    @Schema(description = "接收者是否删除", example = "false")
    private Boolean receiverDeleted = false; // 接收者是否删除

    @Column(name = "group_id")
    @Schema(description = "群聊ID", example = "1")
    private Long groupId;

    @Column(name = "is_group_chat")
    @Schema(description = "是否是群聊", example = "false")
    private Boolean isGroupChat; // 是否是群聊

    @Column(name = "mentioned_users")
    @Schema(description = "被艾特用户ID列表", example = "[1, 2, 3]")
    private List<Long> mentionedUsers; // 被艾特的人

    @Column(name = "created_at", nullable = true, updatable = false)
    @Schema(description = "创建时间", example = "2024-02-04T20:00:00")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = true, updatable = true)
    @Schema(description = "更新时间", example = "2024-02-04T20:30:00")
    private LocalDateTime updatedAt = LocalDateTime.now();

}
