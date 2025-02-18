package com.olivia.demotest2.dto;

public class UserRelationshipDTO {
    private Long currentUserId;
    private Long targetUserId;
    private String relationship;

    private String avatarUrl; //头像

    private String nickname;
    private int followersCount;  //粉丝数

    // 构造方法、getter和setter


    public UserRelationshipDTO(Long currentUserId, Long targetUserId, String relationship, String avatarUrl, String nickname, int followersCount) {
        this.currentUserId = currentUserId;
        this.targetUserId = targetUserId;
        this.relationship = relationship;
        this.avatarUrl = avatarUrl;
        this.nickname = nickname;
        this.followersCount = followersCount;
    }

    public Long getCurrentUserId() {
        return currentUserId;
    }

    public void setCurrentUserId(Long currentUserId) {
        this.currentUserId = currentUserId;
    }

    public Long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(Long targetUserId) {
        this.targetUserId = targetUserId;
    }

    public String getRelationship() {
        return relationship;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }
    public String getAvatarUrl() {
        return avatarUrl;
    }
    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public int getFollowersCount() {
        return followersCount;
    }

    public void setFollowersCount(int followersCount) {
        this.followersCount = followersCount;
    }
}