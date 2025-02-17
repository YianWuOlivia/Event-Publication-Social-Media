package com.olivia.demotest2.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Data
@Schema(description = "用户实体类")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "用户唯一标识", example = "1")
    private Long id;

//    用户唯一ID编号
    @Column(nullable = false, unique = true)
    @Schema(description = "用户ID编号", example = "123456789")
    private String userID;

    @Column(nullable = false, unique = true)
    @Schema(description = "手机号", example = "12345678901")
    private String phoneNumber;

    @Column
    @Schema(description = "密码", example = "password")
    private String password;

    @Column
    @Schema(description = "昵称", example = "Olivia")
    private String nickname;

    @Column(nullable = true, name = "avatar_url")
    @Schema(description = "头像URL")
    private String avatarUrl;

    @Column(nullable = true, name = "followers_count")
    @Schema(description = "关注者数量", example = "10")
    private Integer followersCount = 0;

    @Column(nullable = true, name = "following_count")
    @Schema(description = "关注数量", example = "20")
    private Integer followingCount = 0;

    @Column(nullable = true, name = "friend_count")
    @Schema(description = "人脉数量（好友）", example = "30")
    private Integer friendCount = 0;

    //简介
    @Column(nullable = true, name = "introduction")
    @Schema(description = "简介")
    private String introduction;

    //性别
    @Column(nullable = true, name = "gender")
    @Schema(description = "性别")
    private String gender;

    //生日
    @Column(nullable = true, name = "birthday")
    @Schema(description = "生日")
    private LocalDateTime birthday;

    //地区
    @Column(nullable = true, name = "location")
    @Schema(description = "地区")
    private String location;

    //学校
    @Column(nullable = true, name = "school")
    @Schema(description = "学校")
    private String school;

    //背景图
    @Column(nullable = true, name = "background_image")
    @Schema(description = "背景图URL")
    private String backgroundImage;

    @Column(nullable = false, updatable = false)
    @Schema(description = "创建时间", example = "2024-02-04T20:00:00")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    @Schema(description = "更新时间", example = "2024-02-04T20:30:00")
    private LocalDateTime updatedAt = LocalDateTime.now();


    // Many-to-many relationship for followers
    @JsonIgnore
    @OneToMany(mappedBy = "followedUser")
    @Schema(description = "关注者列表")
    private Set<Follow> followers = new HashSet<>();

    // Many-to-many relationship for following
    @JsonIgnore
    @OneToMany(mappedBy = "follower")
    @Schema(description = "关注列表")
    private Set<Follow> following = new HashSet<>();

    // Set createdAt before persisting the entity
    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }


}

