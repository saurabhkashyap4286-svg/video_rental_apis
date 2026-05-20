package com.rentsvideo.service;

import com.rentsvideo.dto.VideoRequest;
import com.rentsvideo.dto.VideoResponse;
import com.rentsvideo.entity.Video;
import com.rentsvideo.exception.InvalidInputException;
import com.rentsvideo.exception.ResourceNotFoundException;
import com.rentsvideo.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VideoService {
    private final VideoRepository videoRepository;

    public VideoResponse createVideo(VideoRequest request) {
        validateVideoRequest(request);

        Video video = new Video();
        video.setTitle(request.getTitle());
        video.setDirector(request.getDirector());
        video.setGenre(request.getGenre());
        video.setAvailabilityStatus(request.getAvailabilityStatus() != null ? request.getAvailabilityStatus() : true);

        Video savedVideo = videoRepository.save(video);
        return convertToResponse(savedVideo);
    }

    public VideoResponse updateVideo(Long id, VideoRequest request) {
        validateVideoRequest(request);

        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));

        video.setTitle(request.getTitle());
        video.setDirector(request.getDirector());
        video.setGenre(request.getGenre());
        if (request.getAvailabilityStatus() != null) {
            video.setAvailabilityStatus(request.getAvailabilityStatus());
        }

        Video updatedVideo = videoRepository.save(video);
        return convertToResponse(updatedVideo);
    }

    public VideoResponse getVideoById(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
        return convertToResponse(video);
    }

    public List<VideoResponse> getAllVideos() {
        return videoRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<VideoResponse> getAvailableVideos() {
        return videoRepository.findByAvailabilityStatus(true)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public void deleteVideo(Long id) {
        if (!videoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Video not found with id: " + id);
        }
        videoRepository.deleteById(id);
    }

    private void validateVideoRequest(VideoRequest request) {
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new InvalidInputException("Title cannot be empty");
        }
        if (request.getDirector() == null || request.getDirector().trim().isEmpty()) {
            throw new InvalidInputException("Director cannot be empty");
        }
        if (request.getGenre() == null || request.getGenre().trim().isEmpty()) {
            throw new InvalidInputException("Genre cannot be empty");
        }
    }

    private VideoResponse convertToResponse(Video video) {
        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getDirector(),
                video.getGenre(),
                video.getAvailabilityStatus()
        );
    }
}
