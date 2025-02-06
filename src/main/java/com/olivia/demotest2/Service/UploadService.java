package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.Tag;
import com.olivia.demotest2.util.AliOSSUtils;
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

    public Video uploadVideo(MultipartFile file, String filename, String description, Long userId, List<String> tagNames) throws IOException {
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
        video.setUploadDate(LocalDateTime.now());  // Automatically set current time

        // Save to repository
        return videoRepository.save(video);
    }
}
