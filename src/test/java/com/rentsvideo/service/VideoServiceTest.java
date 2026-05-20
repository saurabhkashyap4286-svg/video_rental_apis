package com.rentsvideo.service;

import com.rentsvideo.dto.VideoRequest;
import com.rentsvideo.dto.VideoResponse;
import com.rentsvideo.entity.Video;
import com.rentsvideo.exception.InvalidInputException;
import com.rentsvideo.exception.ResourceNotFoundException;
import com.rentsvideo.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VideoServiceTest {

    @Mock
    private VideoRepository videoRepository;

    @InjectMocks
    private VideoService videoService;

    private Video testVideo;
    private VideoRequest videoRequest;

    @BeforeEach
    void setUp() {
        testVideo = new Video();
        testVideo.setId(1L);
        testVideo.setTitle("The Matrix");
        testVideo.setDirector("Lana Wachowski");
        testVideo.setGenre("Sci-Fi");
        testVideo.setAvailabilityStatus(true);

        videoRequest = new VideoRequest();
        videoRequest.setTitle("The Matrix");
        videoRequest.setDirector("Lana Wachowski");
        videoRequest.setGenre("Sci-Fi");
        videoRequest.setAvailabilityStatus(true);
    }

    @Test
    void testCreateVideoSuccess() {
        when(videoRepository.save(any(Video.class))).thenReturn(testVideo);

        VideoResponse response = videoService.createVideo(videoRequest);

        assertNotNull(response);
        assertEquals("The Matrix", response.getTitle());
        assertEquals("Lana Wachowski", response.getDirector());
        assertEquals("Sci-Fi", response.getGenre());
        verify(videoRepository, times(1)).save(any(Video.class));
    }

    @Test
    void testCreateVideoWithEmptyTitle() {
        videoRequest.setTitle("");

        assertThrows(InvalidInputException.class, () -> {
            videoService.createVideo(videoRequest);
        });
    }

    @Test
    void testUpdateVideoSuccess() {
        when(videoRepository.findById(1L)).thenReturn(Optional.of(testVideo));
        when(videoRepository.save(any(Video.class))).thenReturn(testVideo);

        VideoResponse response = videoService.updateVideo(1L, videoRequest);

        assertNotNull(response);
        assertEquals("The Matrix", response.getTitle());
        verify(videoRepository, times(1)).save(any(Video.class));
    }

    @Test
    void testUpdateVideoNotFound() {
        when(videoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            videoService.updateVideo(999L, videoRequest);
        });
    }

    @Test
    void testGetVideoByIdSuccess() {
        when(videoRepository.findById(1L)).thenReturn(Optional.of(testVideo));

        VideoResponse response = videoService.getVideoById(1L);

        assertNotNull(response);
        assertEquals("The Matrix", response.getTitle());
    }

    @Test
    void testGetVideoByIdNotFound() {
        when(videoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            videoService.getVideoById(999L);
        });
    }

    @Test
    void testGetAllVideos() {
        Video video2 = new Video(2L, "Inception", "Christopher Nolan", "Sci-Fi", true, System.currentTimeMillis());
        when(videoRepository.findAll()).thenReturn(Arrays.asList(testVideo, video2));

        List<VideoResponse> responses = videoService.getAllVideos();

        assertEquals(2, responses.size());
        assertEquals("The Matrix", responses.get(0).getTitle());
        assertEquals("Inception", responses.get(1).getTitle());
    }

    @Test
    void testGetAvailableVideos() {
        Video unavailableVideo = new Video(2L, "Test Movie", "Test Director", "Drama", false, System.currentTimeMillis());
        when(videoRepository.findByAvailabilityStatus(true)).thenReturn(Arrays.asList(testVideo));

        List<VideoResponse> responses = videoService.getAvailableVideos();

        assertEquals(1, responses.size());
        assertTrue(responses.get(0).getAvailabilityStatus());
    }

    @Test
    void testDeleteVideoSuccess() {
        when(videoRepository.existsById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> {
            videoService.deleteVideo(1L);
        });

        verify(videoRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteVideoNotFound() {
        when(videoRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> {
            videoService.deleteVideo(999L);
        });
    }
}
