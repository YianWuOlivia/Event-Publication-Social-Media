package com.olivia.demotest2.controller;

import com.olivia.demotest2.Service.UploadService;
import com.olivia.demotest2.util.JwtTokenProvider;
import com.olivia.demotest2.entity.Video;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/upload")
public class UploadController {
    @Autowired
    private UploadService uploadService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @PostMapping("/video")
    public ResponseEntity<Video> upload(@RequestParam("filename") String filename,
                                        @RequestParam("description") String description,
                                        @RequestParam(value = "tags", required = false) List<String> tagNames,
                                        @RequestParam("file") MultipartFile file,
                                        @RequestHeader("token") String token) throws IOException {
        // Ensure filename is provided and the file is not empty
        if (filename.isEmpty() || file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        // Parse userId from JWT token
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        // Upload video and save to database
        Video video = uploadService.uploadVideo(file, filename, description, userId, tagNames);

        // Return the saved video object
        return ResponseEntity.ok(video);
    }
}
