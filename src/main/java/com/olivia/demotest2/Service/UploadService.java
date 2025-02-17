package com.olivia.demotest2.Service;

import com.olivia.demotest2.Exception.CommentNotFoundException;
import com.olivia.demotest2.Exception.UnauthorizedAccessException;
import com.olivia.demotest2.entity.Tag;
import com.olivia.demotest2.repository.TagRepository;
import com.olivia.demotest2.repository.VideoRepository;
import com.olivia.demotest2.utils.AliOSSUtils;
import com.olivia.demotest2.entity.Video;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UploadService {

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private AliOSSUtils aliOSSUtils;

    public Video uploadVideo(MultipartFile file, String filename, String description, Long userId, List<String> tagNames, Long ActivityId) throws IOException {
        // Upload video to AliOSS and get the URL
        String url = aliOSSUtils.upload(file);

        // Create tags if they don't exist
        Set<Tag> tags = new HashSet<>();
        if (tagNames != null && !tagNames.isEmpty()) {
            for (String tagName : tagNames) {
                // Check if the tag exists in the database, and save it if it's a new tag
                Tag tag = tagRepository.findByName(tagName).orElseGet(() -> {
                    Tag newTag = new Tag(tagName);
                    return tagRepository.save(newTag);  // Save the new tag to the database
                });
                tags.add(tag);
            }
        }

        // Create Video entity
        Video video = new Video();
        video.setFilename(filename);
        video.setUrl(url);
        video.setDescription(description);
        video.setUserId(userId);
        video.setTags(tags);
        video.setLikeCount(0);  // Default value
        if (ActivityId != null) {
            video.setActivityId(ActivityId);
        }
        video.setUploadDate(LocalDateTime.now());  // Automatically set current time

        // Save to repository
        return videoRepository.save(video);
    }

    public Video editVideo(Long videoId, Long userId, String filename, String description, List<String> tagNames, Long activityId) {
        // Find the video by ID
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new CommentNotFoundException("Video not found with ID: " + videoId));

        // Ensure the user is authorized to edit the video
        if (!video.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("User is not authorized to edit this video.");
        }

        // Update fields if provided
        if (filename != null && !filename.isEmpty()) {
            video.setFilename(filename);
        }
        if (description != null && !description.isEmpty()) {
            video.setDescription(description);
        }
        if (tagNames != null) {
            Set<Tag> tags = new HashSet<>();
            for (String tagName : tagNames) {
                Tag tag = tagRepository.findByName(tagName).orElseGet(() -> {
                    Tag newTag = new Tag(tagName);
                    return tagRepository.save(newTag);
                });
                tags.add(tag);
            }
            video.setTags(tags);
        }
        if (activityId != null) {
            video.setActivityId(activityId);
        }

        // Save the updated video
        return videoRepository.save(video);
    }

    public void deleteVideo(Long videoId, Long userId) {
        // Find the video by ID
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new CommentNotFoundException("Video not found with ID: " + videoId));

        // Ensure the user is authorized to delete the video
        if (!video.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("User is not authorized to delete this video.");
        }

        // Delete the video from the repository
        videoRepository.delete(video);
    }


}
