package com.olivia.demotest2.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
@Schema(description = "Represents a comment on a post, activity, or video.")
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Unique identifier of the comment. Auto-generated primary key.", example = "1")
    private Long id;

    @Column(name = "content_id", nullable = false)
    @Schema(description = "ID of the content being commented on.", example = "17")
    private Long contentId;

    @Column(name = "content_type", nullable = false)
    @Schema(description = "Type of content (post, activity, video).", example = "post")
    private String contentType; //post or activity or video

    @Column(name = "parent_id", nullable = true)
    @Schema(description = "Parent comment ID. If it's a top-level comment, this is 0. If it's a reply, this is the ID of the parent comment.", example = "0")
    private Long parentId; //0 if first class comment under post,
    // if it is the reply of a specific comment, then set to the id of that parent comment

    @Column(nullable = true)
    @Schema(description = "If it's a reply to another second class comment, this holds the ID of the comment being replied to. Default 0.", example = "10")
    private Long replyTo; //前端传一个replyTo是Long类型是指三级评论回应的二级评论的id，后端搜索这个id找到二级评论的userName并存入数据库replytoName
    //二级平论和一级评论都不用传递这个参数，default为0

    @Column(nullable = true)
    @Schema(description = "Username of the user being replied to.", example = "JohnDoe")
    private String replyToName;

    @Column(name = "user_id", nullable = false)
    @Schema(description = "ID of the user who created the comment.", example = "200")
    private Long userId;

    @Column(nullable = true)
    @Schema(description = "Username of the commenter. Retrieved from userId.", example = "评论者用户名")
    private String userName; //前端createcomment时候只传userId后端自己根据userId查询user的nickname然后存进数据库

    @Column(nullable = true)
    @Schema(description = "Avatar URL of the commenter.", example = "https://example.com/avatar.jpg")
    private String avatar; //avatar url of the creator

    @Column(columnDefinition = "TEXT", nullable = false)
    @Schema(description = "The actual content of the comment.", example = "This is a great post!")
    private String content;

    @Column(name = "like_Count", nullable = true)
    @Schema(description = "Number of likes the comment has received.", example = "42")
    private Integer likeCount = 0; // Default value

    @Column(name = "status", nullable = true)
    @Schema(description = "Status of the comment (0 = active, 1 = deleted).", example = "0")
    private Integer status = 0; // Default value

    @Column(name = "created_at", nullable = true, updatable = false)
    @Schema(description = "Timestamp when the comment was created.", example = "2024-02-19T12:34:56")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = true, updatable = true)
    @Schema(description = "Timestamp when the comment was last updated.", example = "2024-02-19T12:35:10")
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Getters and Setters


    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getContentId() {
        return contentId;
    }

    public void setContentId(Long contentId) {
        this.contentId = contentId;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }


    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setReplyTo(Long replyTo) {
        this.replyTo = replyTo;
    }

    public String getReplyToName() {
        return replyToName;
    }

    public void setReplyToName(String replyToName) {
        this.replyToName = replyToName;
    }

    public Long getReplyTo() {
        return replyTo;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    @Override
    public String toString() {
        return "Comment{" +
                "id=" + id +
                ", contentId=" + contentId +
                ", contentType='" + contentType + '\'' +
                ", parentId=" + parentId +
                ", userId=" + userId +
                ", content='" + content + '\'' +
                ", likeCount=" + likeCount +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}