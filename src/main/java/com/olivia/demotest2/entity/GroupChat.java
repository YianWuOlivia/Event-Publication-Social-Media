package com.olivia.demotest2.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "group_chat")
@Data
public class GroupChat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "activity_id", nullable = false, unique = true)
    @Schema(description = "关联的活动ID", example = "123456789")
    private Long activityId; // 关联的活动ID，活动发布后自动生成

    @Column(name = "owner_id", nullable = false)
    @Schema(description = "群主ID", example = "123456789")
    private Long ownerId; // 群主（即活动创建者）

    @Column(name = "created_time", nullable = false)
    @Schema(description = "创建时间", example = "2023-07-01T12:34:56")
    private LocalDateTime createdTime;

    @OneToMany(mappedBy = "groupChat", cascade = CascadeType.ALL, orphanRemoval = true)
    @Schema(description = "群成员列表")
    private Set<GroupMember> members;

    @Column(name = "group_name", nullable = false)
    @Schema(description = "群聊名称", example = "示例群聊")
    private String groupName;

    @Column(name = "group_avatar", nullable = false)
    @Schema(description = "群聊头像", example = "https://example.com/avatar.jpg")
    private String groupAvatar;

    @Column(name = "group_description", nullable = false)
    @Schema(description = "群聊描述", example = "这是一个示例群聊")
    private String groupDescription;

    @Column(name = "last_message_timestamp")
    @Schema(description = "最新消息时间", example = "1707052800000")  // 示例时间戳（毫秒级）
    private Long lastMessageTimestamp;

    //群公告
    @Column(name = "group_notice")
    @Schema(description = "群公告", example = "这是一个示例群公告")
    private String groupNotice;

    @PrePersist
    public void prePersist() {
        createdTime = LocalDateTime.now();
    }

}
