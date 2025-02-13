package com.olivia.demotest2.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "group_member")
@Data
public class GroupMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "group_chat_id", nullable = false)
    @Schema(description = "关联的群聊")
    private GroupChat groupChat; // 关联的群聊

    @Column(name = "user_id", nullable = false)
    @Schema(description = "用户ID")
    private Long userId; // 用户ID

    @Column(name = "joined_time", nullable = false)
    @Schema(description = "加入时间")
    private java.time.LocalDateTime joinedTime;

    @Column(name = "role", nullable = false)
    @Schema(description = "角色（OWNER: 群主,ADMIN:管理员, MEMBER: 成员）")
    private String role;

    @Column(name = "nickname")
    @Schema(description = "昵称")
    private String nickname;

    @Column(name = "avatar")
    @Schema(description = "头像")
    private String avatar;


    @Column(name = "is_banned")
    @Schema(description = "是否被禁言")
    private Boolean isBanned;

    //未读消息数
    @Column(name = "unread_count")
    @Schema(description = "未读消息数")
    private Integer unreadCount;

    //最新消息
    @Column(name = "last_message")
    @Schema(description = "最新消息")
    private String lastMessage;

    @Column(name = "last_message_timestamp")
    @Schema(description = "最新消息时间")
    private Long lastMessageTimestamp;

    //最后已读消息时间戳
    @Column(name = "last_read_timestamp")
    @Schema(description = "最后已读消息时间戳", example = "1707052800000")
    private Long lastReadTimestamp;

    @PrePersist
    public void prePersist() {
        joinedTime = java.time.LocalDateTime.now();
    }

}
