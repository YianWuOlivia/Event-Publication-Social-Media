package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.Tag;
import com.olivia.demotest2.entity.Video;
import com.olivia.demotest2.repository.CommentRepository;
import com.olivia.demotest2.repository.TagRepository;
import com.olivia.demotest2.repository.UserBehaviorLogRepository;
import com.olivia.demotest2.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class VideoService {
    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private UserBehaviorLogRepository userBehaviorLogRepository;

    @Autowired
    private CommentRepository commentRepository;

    public void deleteVideo(Long id) {
        videoRepository.deleteById(id);
    }

    public void incrementViews(Long videoId) {
        Video video = videoRepository.findById(videoId).get();
        video.setViewCount(video.getViewCount() + 1);
        videoRepository.save(video);
    }

    public void incrementLikes(Long videoId) {
        Video video = videoRepository.findById(videoId).get();
        video.setLikeCount(video.getLikeCount() + 1);
        videoRepository.save(video);
    }

    @Transactional
    public void deleteVideoWithComments(Long videoId) {
        // Delete comments first
        commentRepository.deleteByContentIdAndContentType(videoId, "video");

        // Delete post
        videoRepository.deleteById(videoId);
    }

    public List<Video> recommendVideos(Long userId) {
        // Step 1: Get all tags of videos the user has watched
        Set<Tag> watchedTags = getWatchedTags(userId);

        // Step 2: Find videos that have the same tags and the user has not interacted with
        List<Video> recommendedVideos = videoRepository.findVideosByTagsNotSeenByUser(userId, watchedTags);

        // Step 3: Shuffle the result to randomize the recommendation
        Random rand = new Random();
        recommendedVideos.sort((v1, v2) -> rand.nextInt(3) - 1); // Randomize the order
        // Step 4: If there are less than 20 videos, fetch the most popular videos
        if (recommendedVideos.size() < 20) {
            int videosNeeded = 20 - recommendedVideos.size();

            // Fetch the most popular videos using pagination
            Pageable pageable = PageRequest.of(0, videosNeeded);  // Get only the "videosNeeded" most popular videos
            List<Video> mostPopularVideos = videoRepository.findMostPopularVideos(pageable);

            // Add the most popular videos to the recommended list
            recommendedVideos.addAll(mostPopularVideos);
        }
        // Step 4: Return the first 20 recommended videos
        return recommendedVideos.stream().limit(20).collect(Collectors.toList());
    }

    private Set<Tag> getWatchedTags(Long userId) {
        // Step 1: Find all the contentIds that the user has interacted with (viewed videos)
        List<Long> watchedVideoIds = userBehaviorLogRepository.findDistinctContentIdsByUserIdAndContentType(userId, "Video");

        // Step 3: Fetch the videos with their tags from the database
        List<Video> watchedVideos = videoRepository.findVideosWithTagsByIds(watchedVideoIds);

        // Step 4: Extract tags from these videos
        Set<Tag> watchedTags = watchedVideos.stream()
                .flatMap(video -> video.getTags().stream())  // Assuming `getTags()` exists on Video
                .collect(Collectors.toSet());

        return watchedTags;
    }
}
