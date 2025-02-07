package com.olivia.demotest2.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import javax.validation.constraints.Max;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "activities")
@Schema(description = "活动实体类")
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "活动的唯一标识符,主键自增", example = "1")
    private Long id;

    @Column(nullable = false)
    @Schema(description = "活动标题", example = "瑜伽课程")
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    @Schema(description = "活动的详细描述", example = "一场适合所有级别的放松瑜伽课程。")
    private String description;

    @Column(nullable = false)
    @Schema(description = "活动类别 （注意：必须是最小的三级分类！）", example = "瑜伽普拉提")
    private String category;

    @Column(nullable = false)
    @Schema(description = "活动开始时间", example = "2025-02-10T08:00:00")
    private LocalDateTime startTime;

    @Column(nullable = false)
    @Schema(description = "活动结束时间", example = "2025-02-10T10:00:00")
    private LocalDateTime endTime;

    @Column(nullable = false)
    @Schema(description = "活动地点", example = "纽约中央公园")
    private String location;

    @Column(nullable = false)
    @Schema(description = "活动创建者的用户ID", example = "2")
    private Long creatorId;

    @Column
    @Schema(description = "活动创建的时间戳，会自动生成", example = "2025-02-01T12:00:00")
    private LocalDateTime createdTime;

    @Column
    @Schema(description = "活动最后更新的时间戳，会自动生成", example = "2025-02-05T15:00:00")
    private LocalDateTime updatedTime;

    @Column(nullable = false)
    @Schema(description = "活动的最大参与人数", example = "50")
    private Integer maxParticipants;

    @Column
    @Schema(description = "当前已报名的参与人数", example = "10")
    private Integer currentParticipants;

    @Column(name = "views", nullable = false)
    @Schema(description = "活动的浏览次数，default=0", example = "100")
    private Integer views = 0;  // Default value

    @Column(name = "likes", nullable = false)
    @Schema(description = "活动的点赞数量", example = "25")
    private Integer likes = 0;  // Default value

    @Column(name = "collects")
    @Schema(description = "活动的收藏数量", example = "5")
    private Integer collects = 0;

    @Column(name = "longitude")
    @Schema(description = "活动地点的经度", example = "-73.935242")
    private Double longitude;

    @Column(name = "latitude")
    @Schema(description = "活动地点的纬度", example = "40.730610")
    private Double latitude;

    @Column(name = "status")
    @Schema(description = "活动状态", example = "active", allowableValues = {"active", "cancelled_by_creator", "completed"})
    private String status; // E.g., "active", "cancelled_by_creator"

//    @PrePersist
//    public void prePersist() {
//        if (currentParticipants == null) {
//            currentParticipants = 0;
//        }
//    }

    @ElementCollection
    @CollectionTable(name = "activity_images", joinColumns = @JoinColumn(name = "activity_id"))
    @Column(name = "image_url")
    @Max(9)
    private List<String> images;


    // New price field added
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    @PrePersist
    public void prePersist() {
        if (currentParticipants == null) {
            currentParticipants = 0;
            likes = 0;
            views = 0;
            collects = 0;
            status = "active";
        }
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getViews() {
        return views;
    }

    public void setViews(Integer views) {
        this.views = views;
    }

    public Integer getLikes() {
        return likes;
    }

    public void setLikes(Integer likes) {
        this.likes = likes;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Long getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(Long creatorId) {
        this.creatorId = creatorId;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
    }

    public Integer getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(Integer maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public Integer getCurrentParticipants() {
        return currentParticipants;
    }

    public void setCurrentParticipants(Integer currentParticipants) {
        this.currentParticipants = currentParticipants;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public Integer getCollects() {
        return collects;
    }

    public void setCollects(Integer collects) {
        this.collects = collects;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Activity{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", category='" + category + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", location='" + location + '\'' +
                ", creatorId=" + creatorId +
                ", createdTime=" + createdTime +
                ", updatedTime=" + updatedTime +
                ", maxParticipants=" + maxParticipants +
                ", currentParticipants=" + currentParticipants +
                ", views=" + views +
                ", likes=" + likes +
                ", collects=" + collects +
                ", images=" + images +
                ", price=" + price +
                ", status='" + status + '\'' +
                '}';
    }
}

