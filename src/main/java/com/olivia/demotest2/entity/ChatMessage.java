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
    @Schema(description = "接收者ID  私聊的时候有，如果是群聊就不需要这个字段", example = "2")
    private Long receiver;

    @Column(name = "content", nullable = false)
    @Schema(description = "消息内容", example = "你好，我是小明。（文字，或者多媒体的访问URL）")
    private String content;

    @Column(name = "message_type", nullable = false)
    @Schema(description = "消息类型", example = "TEXT(文本), IMG(图片), VIDEO(视频), AUDIO(语音)  必传")
    private String messageType;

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

    @Column(name = "chat_id")
    @Schema(description = "群聊ID或者会话ID  必传", example = "1")
    private Long chatId;

    @Column(name = "is_group_chat")
    @Schema(description = "是否是群聊", example = "false")
    private Boolean isGroupChat; // 是否是群聊

    @Column(name = "timestamp")
    @Schema(description = "消息发送时间戳", example = "1707052800000")
    private Long timestamp;

    @Column(name = "is_mention_all")
    @Schema(description = "是否艾特所有人", example = "false")
    private Boolean isMentionAll;

    @Column(name = "is_mentioned")
    @Schema(description = "是否被艾特了", example = "false")
    private Boolean isMentioned;

}
