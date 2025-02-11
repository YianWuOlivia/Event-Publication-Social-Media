package com.olivia.demotest2.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "group_member")
public class GroupMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "group_chat_id", nullable = false)
    private GroupChat groupChat; // 关联的群聊

    @Column(name = "user_id", nullable = false)
    private Long userId; // 用户ID

    @Column(name = "joined_time", nullable = false)
    private java.time.LocalDateTime joinedTime;

    @PrePersist
    public void prePersist() {
        joinedTime = java.time.LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public GroupChat getGroupChat() {
        return groupChat;
    }

    public void setGroupChat(GroupChat groupChat) {
        this.groupChat = groupChat;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public java.time.LocalDateTime getJoinedTime() {
        return joinedTime;
    }

    public void setJoinedTime(java.time.LocalDateTime joinedTime) {
        this.joinedTime = joinedTime;
    }
}
