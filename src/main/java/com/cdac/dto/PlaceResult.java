package com.cdac.dto;

public class PlaceResult {
    private String id, name, address, priceLevel, googleMapsUri, photoName, openNow;
    private Double latitude, longitude, rating, distanceKm;
    private Integer userRatingCount;
    private Boolean servesVegetarianFood;
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getAddress(){return address;} public void setAddress(String v){address=v;}
    public String getPriceLevel(){return priceLevel;} public void setPriceLevel(String v){priceLevel=v;}
    public String getGoogleMapsUri(){return googleMapsUri;} public void setGoogleMapsUri(String v){googleMapsUri=v;}
    public String getPhotoName(){return photoName;} public void setPhotoName(String v){photoName=v;}
    public String getOpenNow(){return openNow;} public void setOpenNow(String v){openNow=v;}
    public Double getLatitude(){return latitude;} public void setLatitude(Double v){latitude=v;}
    public Double getLongitude(){return longitude;} public void setLongitude(Double v){longitude=v;}
    public Double getRating(){return rating;} public void setRating(Double v){rating=v;}
    public Double getDistanceKm(){return distanceKm;} public void setDistanceKm(Double v){distanceKm=v;}
    public Integer getUserRatingCount(){return userRatingCount;} public void setUserRatingCount(Integer v){userRatingCount=v;}
    public Boolean getServesVegetarianFood(){return servesVegetarianFood;} public void setServesVegetarianFood(Boolean v){servesVegetarianFood=v;}
}
