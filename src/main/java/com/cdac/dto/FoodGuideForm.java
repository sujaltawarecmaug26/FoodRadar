package com.cdac.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public class FoodGuideForm {
    @NotBlank @Size(max=120) private String title;
    @NotBlank @Size(max=180) private String area;
    @NotBlank @Size(max=60) private String category;
    @NotBlank @Size(max=1000) private String description;
    private boolean active = true;
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getArea(){return area;} public void setArea(String v){area=v;}
    public String getCategory(){return category;} public void setCategory(String v){category=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
}
