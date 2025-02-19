package com.olivia.demotest2.entity;



import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "conversations")
@Schema(description = "对话实体类")
@Data
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "对话唯一标识", example = "1001")
    private Long id;

    @Column(name = "type")
    @Schema(description = "对话类型（PRIVATE: 私聊, GROUP: 群聊）", example = "PRIVATE")
    private String type;

    @Column(name = "user_id")
    @Schema(description = "当前用户ID", example = "12345")
    private Long userId;

    @Column(name = "target_id")
    @Schema(description = "对方用户ID（私聊）或群组ID（群聊）", example = "67890")
    private Long targetId;

    @Column(name = "target_name")
    @Schema(description = "对方名称（用户昵称/群名）", example = "张三")
    private String targetName;

    @Column(name = "target_avatar")
    @Schema(description = "对方头像 URL", example = "https://example.com/avatar.jpg")
    private String targetAvatar;

    @Column(name = "last_message")
    @Schema(description = "最新一条消息内容", example = "你好，最近怎么样？")
    private String lastMessage;

    @Column(name = "last_message_timestamp")
    @Schema(description = "最新消息时间", example = "1707052800000")  // 示例时间戳（毫秒级）
    private Long lastMessageTimestamp;

    @Column(name = "unread_count")
    @Schema(description = "未读消息数", example = "2")
    private Integer unreadCount;

    @Column(name = "deleted")
    @Schema(description = "是否删除", example = "false")
    private Boolean deleted = false;

    @Column(name = "relation_type")
    @Schema(description = "关系类型（FRIEND: 好友, STRANGER: 陌生人）", example = "FRIEND")
    private String relationType;

    @Column(name = "first_message_sent")
    @Schema(description = "是否发送过第一条消息（仅对陌生人会话有效）", example = "true")
    private Boolean firstMessageSent = false;

    @Column(name = "replied")
    @Schema(description = "对方是否回复", example = "false")
    private Boolean replied = false;

    @Column(name = "is_activity_contact")
    @Schema(description = "是否是向活动发起者的会话", example = "true")
    private Boolean isActivityContact = false;

    //最后已读消息时间戳
    @Column(name = "last_read_timestamp")
    @Schema(description = "最后已读消息时间戳", example = "1707052800000")
    private Long lastReadTimestamp;

    @Column(name = "created_timestamp")
    @Schema(description = "创建时间戳")
    private Long createdTimestamp;

    //是否置顶
    @Column(name = "is_top")
    @Schema(description = "是否置顶", example = "true")
    private Boolean isTop = false;

    //是否免打扰
    @Column(name= "is_disturb")
    @Schema(description = "是否免打扰", example = "true")
    private Boolean isDisturb = false;



//    @Column(name = "created_at", nullable = true, updatable = false)
//    @Schema(description = "创建时间", example = "2024-02-04T20:00:00")
//    private LocalDateTime createdAt = LocalDateTime.now();
//
//    @Column(name = "updated_at", nullable = true, updatable = true)
//    @Schema(description = "更新时间", example = "2024-02-04T20:30:00")
//    private LocalDateTime updatedAt = LocalDateTime.now();

}