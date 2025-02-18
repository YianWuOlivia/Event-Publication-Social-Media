package com.olivia.demotest2.dto;

public class UserRelationshipDTO {
    private Long currentUserId;
    private Long targetUserId;
    private String relationship;

    // 构造方法、getter和setter
    public UserRelationshipDTO(Long currentUserId, Long targetUserId, String relationship) {
        this.currentUserId = currentUserId;
        this.targetUserId = targetUserId;
        this.relationship = relationship;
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
}