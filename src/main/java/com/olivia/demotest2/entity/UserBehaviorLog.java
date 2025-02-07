package com.olivia.demotest2.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_behavior_log")
@Schema(description = "用户行为日志实体类")
@Data
public class UserBehaviorLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "日志唯一标识", example = "1")
    private Long id;

    @Column(name = "user_id")
    @Schema(description = "用户唯一标识", example = "1")
    private Long userId;

    @Column(name = "content_id")
    @Schema(description = "内容唯一标识", example = "1")
    private Long contentId;

    @Column(name = "content_type") //Post for posts and Activity for activities and Video for videos
    @Schema(description = "内容类型（Post, Activity, Video）", example = "Post")
    private String contentType;

    @Column(name = "interaction_type")
    @Schema(description = "交互类型（like, view, comment, collect, register, cancel_registration）", example = "like")
    private String interactionType; //like or view or comment or collect or register or cancel_registration

    @Column(name = "created_at")
    @Schema(description = "创建时间", example = "2023-07-05T12:34:56")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @Schema(description = "更新时间", example = "2023-07-05T12:34:56")
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Set createdAt before persisting the entity
    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

}
