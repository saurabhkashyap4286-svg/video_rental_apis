package com.rentsvideo.controller;

import com.rentsvideo.dto.VideoRequest;
import com.rentsvideo.dto.VideoResponse;
import com.rentsvideo.service.VideoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoController {
    private final VideoService videoService;

    /**
     * Public endpoint: Get all available videos
     * GET /api/videos/available
     */
    @GetMapping("/available")
    public ResponseEntity<List<VideoResponse>> getAvailableVideos() {
        List<VideoResponse> videos = videoService.getAvailableVideos();
        return ResponseEntity.ok(videos);
    }

    /**
     * Public endpoint: Get all videos
     * GET /api/videos
     */
    @GetMapping
    public ResponseEntity<List<VideoResponse>> getAllVideos() {
        List<VideoResponse> videos = videoService.getAllVideos();
        return ResponseEntity.ok(videos);
    }

    /**
     * Public endpoint: Get video by ID
     * GET /api/videos/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<VideoResponse> getVideoById(@PathVariable Long id) {
        VideoResponse video = videoService.getVideoById(id);
        return ResponseEntity.ok(video);
    }

    /**
     * Private endpoint (ADMIN only): Create a new video
     * POST /api/videos
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VideoResponse> createVideo(@RequestBody VideoRequest request) {
        VideoResponse response = videoService.createVideo(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Private endpoint (ADMIN only): Update an existing video
     * PUT /api/videos/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VideoResponse> updateVideo(@PathVariable Long id, @RequestBody VideoRequest request) {
        VideoResponse response = videoService.updateVideo(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Private endpoint (ADMIN only): Delete a video
     * DELETE /api/videos/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteVideo(@PathVariable Long id) {
        videoService.deleteVideo(id);
        return ResponseEntity.ok("Video deleted successfully");
    }
}
