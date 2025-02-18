package com.olivia.demotest2.controller;

import com.olivia.demotest2.Service.UploadService;
import com.olivia.demotest2.utils.AliOSSUtils;
import com.olivia.demotest2.utils.JwtTokenProvider;
import com.olivia.demotest2.entity.Video;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@Tag(name = "UploadController", description = "文件上传/修改接口")
@RequestMapping("/upload")
public class UploadController {
    @Autowired
    private UploadService uploadService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private AliOSSUtils aliOSSUtils;

    /**
     * 上传视频
     * @param filename
     * @param description
     * @param tagNames
     * @param file
     * @param token
     * @return
     * @throws IOException
     */
    @PostMapping("/video")
    @Operation(
            summary = "Upload a video",
            description = "Uploads a video file along with metadata such as filename, description, tags, and an optional activity ID. Requires a valid JWT token."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully uploaded the video and returned the video details",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Video.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: Missing required fields or file is empty",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized: Invalid or missing JWT token",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content
            )
    })
    public ResponseEntity<Video> upload(@RequestParam("filename")
                                            @Parameter(description = "Name of the video (视频的title）", example = "今天去参加了活动！") String filename,

                                        @RequestParam("description")
                                            @Parameter(description = "Short description of the video", example = "This is a demo video") String description,

                                        @RequestParam(value = "tags", required = false)
                                            @Parameter(description = "List of tags associated with the video", example = "[\"tutorial\", \"demo\"]") List<String> tagNames,

                                        @RequestParam("file")
                                            @Parameter(description = "Video file to be uploaded") MultipartFile file,

                                        @RequestParam(value = "ActivityId", required = false)
                                            @Parameter(description = "Optional ID of the related activity", example = "24") Long ActivityId,

                                        @RequestHeader("token")
                                            @Parameter(description = "JWT token for authentication") String token) throws IOException {
        // Ensure filename is provided and the file is not empty
        if (filename.isEmpty() || file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        // Parse userId from JWT token
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        // Upload video and save to database
        Video video = uploadService.uploadVideo(file, filename, description, userId, tagNames, ActivityId);

        // Return the saved video object
        return ResponseEntity.ok(video);
    }


    @PutMapping("/video/edit/{id}")
    @Operation(
            summary = "Edit an uploaded video",
            description = "Updates details of an already uploaded video, such as filename, description, tags, and activity ID. Requires a valid JWT token."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully updated the video details",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Video.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: Missing required fields",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized: Invalid or missing JWT token",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Not found: Video with the given ID does not exist",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content
            )
    })
    public ResponseEntity<Video> editVideo(@PathVariable("id")
                                           @Parameter(description = "ID of the video to be edited", example = "123") Long videoId,

                                           @RequestParam(value = "filename", required = false)
                                           @Parameter(description = "Updated name of the video", example = "Updated video title") String filename,

                                           @RequestParam(value = "description", required = false)
                                           @Parameter(description = "Updated description of the video", example = "Updated description") String description,

                                           @RequestParam(value = "tags", required = false)
                                           @Parameter(description = "Updated list of tags", example = "[\"updatedTag1\", \"updatedTag2\"]") List<String> tagNames,

                                           @RequestParam(value = "ActivityId", required = false)
                                           @Parameter(description = "Updated activity ID", example = "42") Long activityId,

                                           @RequestHeader("token")
                                           @Parameter(description = "JWT token for authentication") String token) {
        // Parse userId from JWT token
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        // Edit video details
        Video updatedVideo = uploadService.editVideo(videoId, userId, filename, description, tagNames, activityId);

        // Return the updated video object
        return ResponseEntity.ok(updatedVideo);
    }

    @DeleteMapping("/delete/video/{id}")
    @Operation(
            summary = "Delete a video",
            description = "Deletes a video by its ID. Requires a valid JWT token."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully deleted the video",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized: Invalid or missing JWT token",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Not found: Video with the given ID does not exist",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content
            )
    })
    public ResponseEntity<Void> deleteVideo(@PathVariable("id")
                                            @Parameter(description = "ID of the video to be deleted", example = "123") Long videoId,
                                            @RequestHeader("token")
                                            @Parameter(description = "JWT token for authentication") String token) {
        // Parse userId from JWT token
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        // Delete the video
        uploadService.deleteVideo(videoId, userId);

        // Return no content response
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "聊天模块用于上传多媒体")
    @ApiResponse(responseCode = "200", description = "成功上传并返回访问url",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = String.class)))  // 返回的是文件的访问URL，类型为String
    @PostMapping("/file")
    public String uploadFile(@RequestParam("file") @Parameter(description = "文件") MultipartFile file) throws IOException {
        // 调用工具类的上传方法
        return aliOSSUtils.upload(file);  // 返回文件的访问URL
    }
}
