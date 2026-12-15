package com.cdac.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="search_history", indexes=@Index(name="idx_search_user_date", columnList="user_id,created_at"))
public class SearchHistory {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="user_id", nullable=false) private User user;
    @Column(name="location_label", length=180) private String locationLabel;
    @Column(name="radius_meters") private Integer radiusMeters;
    @Column(name="search_keyword", length=100) private String searchKeyword;
    @Column(name="price_filter", length=30) private String priceFilter;
    @Column(name="rating_filter") private Double ratingFilter;
    @Column(name="created_at", nullable=false, updatable=false) private LocalDateTime createdAt;
    @PrePersist void created(){createdAt=LocalDateTime.now();}
    public Long getId(){return id;} public User getUser(){return user;} public void setUser(User v){user=v;}
    public String getLocationLabel(){return locationLabel;} public void setLocationLabel(String v){locationLabel=v;}
    public Integer getRadiusMeters(){return radiusMeters;} public void setRadiusMeters(Integer v){radiusMeters=v;}
    public String getSearchKeyword(){return searchKeyword;} public void setSearchKeyword(String v){searchKeyword=v;}
    public String getPriceFilter(){return priceFilter;} public void setPriceFilter(String v){priceFilter=v;}
    public Double getRatingFilter(){return ratingFilter;} public void setRatingFilter(Double v){ratingFilter=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
