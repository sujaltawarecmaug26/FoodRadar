package com.cdac.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="favourites", uniqueConstraints=@UniqueConstraint(name="uk_favourite_user_place", columnNames={"user_id","google_place_id"}))
public class Favourite {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="user_id", nullable=false) private User user;
    @Column(name="google_place_id", nullable=false, length=180) private String googlePlaceId;
    @Column(name="place_name", length=200) private String placeName;
    @Column(name="created_at", nullable=false, updatable=false) private LocalDateTime createdAt;
    @PrePersist void created(){createdAt=LocalDateTime.now();}
    public Long getId(){return id;} public User getUser(){return user;} public void setUser(User v){user=v;}
    public String getGooglePlaceId(){return googlePlaceId;} public void setGooglePlaceId(String v){googlePlaceId=v;}
    public String getPlaceName(){return placeName;} public void setPlaceName(String v){placeName=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
