package com.rentsvideo.dto;

public class RentalResponse {
    private Long id;
    private Long videoId;
    private String title;
    private String director;
    private String genre;
    private Boolean active;
    private Long rentedAt;
    private Long returnedAt;

    public RentalResponse() {}

    public RentalResponse(Long id, Long videoId, String title, String director, String genre, Boolean active, Long rentedAt, Long returnedAt) {
        this.id = id;
        this.videoId = videoId;
        this.title = title;
        this.director = director;
        this.genre = genre;
        this.active = active;
        this.rentedAt = rentedAt;
        this.returnedAt = returnedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVideoId() {
        return videoId;
    }

    public void setVideoId(Long videoId) {
        this.videoId = videoId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Long getRentedAt() {
        return rentedAt;
    }

    public void setRentedAt(Long rentedAt) {
        this.rentedAt = rentedAt;
    }

    public Long getReturnedAt() {
        return returnedAt;
    }

    public void setReturnedAt(Long returnedAt) {
        this.returnedAt = returnedAt;
    }
}
