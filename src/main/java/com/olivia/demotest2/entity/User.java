package com.olivia.demotest2.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String phoneNumber;

    private String password;
    private String nickname;
    private String avatarUrl;
    @Column(nullable = true, name = "followers_count")
    private int followersCount = 0;

    //简介
    @Column(nullable = true, name = "introduction")
    private String introduction;

    //性别
    @Column(nullable = true, name = "gender")
    private String gender;

    //生日
    @Column(nullable = true, name = "birthday")
    private LocalDateTime birthday;

    //地区
    @Column(nullable = true, name = "location")
    private String location;

    //学校
    @Column(nullable = true, name = "school")
    private String school;

    //背景图
    @Column(nullable = true, name = "background_image")
    private String backgroundImage;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt = LocalDateTime.now();


    // Many-to-many relationship for followers
    @JsonIgnore
    @OneToMany(mappedBy = "followedUser")
    private Set<Follow> followers = new HashSet<>();

    // Many-to-many relationship for following
    @JsonIgnore
    @OneToMany(mappedBy = "follower")
    private Set<Follow> following = new HashSet<>();

    // Set createdAt before persisting the entity
    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }


}

