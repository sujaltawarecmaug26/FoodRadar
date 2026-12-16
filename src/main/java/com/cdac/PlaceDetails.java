package com.cdac.dto;
import java.util.List;
public class PlaceDetails {
    private PlaceResult place;
    private String phone, website, formattedHours;
    private List<String> weekdayDescriptions;
    public PlaceResult getPlace(){return place;} public void setPlace(PlaceResult v){place=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    public String getWebsite(){return website;} public void setWebsite(String v){website=v;}
    public String getFormattedHours(){return formattedHours;} public void setFormattedHours(String v){formattedHours=v;}
    public List<String> getWeekdayDescriptions(){return weekdayDescriptions;} public void setWeekdayDescriptions(List<String> v){weekdayDescriptions=v;}
}
