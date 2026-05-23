package com.rentsvideo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "rentals")
public class Rental {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "video_id", nullable = false)
    private Video video;

    @Column(name = "rented_at", nullable = false, updatable = false)
    private Long rentedAt = System.currentTimeMillis();

    @Column(name = "returned_at")
    private Long returnedAt;

    @Column(nullable = false)
    private Boolean active = true;

    public Rental() {}

    public Rental(Long id, User user, Video video, Long rentedAt, Long returnedAt, Boolean active) {
        this.id = id;
        this.user = user;
        this.video = video;
        this.rentedAt = rentedAt;
        this.returnedAt = returnedAt;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Video getVideo() {
        return video;
    }

    public void setVideo(Video video) {
        this.video = video;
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

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
