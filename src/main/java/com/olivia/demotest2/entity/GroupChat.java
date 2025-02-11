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
    private Long activityId; // 关联的活动ID，活动发布后自动生成

    @Column(name = "owner_id", nullable = false)
    private Long ownerId; // 群主（即活动创建者）

    @Column(name = "created_time", nullable = false)
    private LocalDateTime createdTime;

    @OneToMany(mappedBy = "groupChat", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<GroupMember> members;

    @Column(name = "group_name", nullable = false)
    private String groupName;

    @Column(name = "group_avatar", nullable = false)
    private String groupAvatar;

    @Column(name = "group_description", nullable = false)
    private String groupDescription;

    @Column(name = "last_message_timestamp")
    @Schema(description = "最新消息时间", example = "1707052800000")  // 示例时间戳（毫秒级）
    private Long lastMessageTimestamp;

    @PrePersist
    public void prePersist() {
        createdTime = LocalDateTime.now();
    }

}
