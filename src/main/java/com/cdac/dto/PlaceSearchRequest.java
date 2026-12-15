package com.cdac.dto;

import jakarta.validation.constraints.*;
import com.cdac.service.InputRules;
public class PlaceSearchRequest {
    @DecimalMin("-90") @DecimalMax("90") private Double latitude;
    @DecimalMin("-180") @DecimalMax("180") private Double longitude;
    @Min(500) @Max(50000) private Integer radiusMeters = 5000;
    @Size(max=100) private String keyword;
    @Size(max=180, message=InputRules.AREA_ERROR)
    @Pattern(regexp=InputRules.AREA, message=InputRules.AREA_ERROR)
    private String locationText;
    @Size(max=36) private String selection;
    public String getSelection(){return selection;}
    public void setSelection(String value){selection=value;}

    @AssertTrue(message=InputRules.AREA_ERROR)
    public boolean isLocationValid() {
        if (latitude != null || longitude != null) {
            return "nearby".equals(mode) && locationText == null && InputRules.coordinates(latitude, longitude);
        }
        return InputRules.validArea(locationText);
    }

    public boolean usesGps() { return latitude != null && longitude != null; }
    @Pattern(regexp = "ANY|PRICE_LEVEL_(FREE|INEXPENSIVE|MODERATE|EXPENSIVE|VERY_EXPENSIVE)|^$")
    private String priceLevel;
    @DecimalMin("0") @DecimalMax("5") private Double minRating;
    private Boolean vegetarianOnly = false;
    @NotNull @Pattern(regexp = "nearby|text") private String mode = "nearby";

    public Double getLatitude(){return latitude;} public void setLatitude(Double v){latitude=v;}
    public Double getLongitude(){return longitude;} public void setLongitude(Double v){longitude=v;}
    public Integer getRadiusMeters(){return radiusMeters;} public void setRadiusMeters(Integer v){radiusMeters=v;}
    public String getKeyword(){return keyword;} public void setKeyword(String v){keyword=v;}
    public String getLocationText(){return locationText;} public void setLocationText(String v){locationText=(v == null || v.isEmpty()) ? null : InputRules.normalize(v);}
    public String getPriceLevel(){return priceLevel;} public void setPriceLevel(String v){priceLevel=v;}
    public Double getMinRating(){return minRating;} public void setMinRating(Double v){minRating=v;}
    public Boolean getVegetarianOnly(){return vegetarianOnly;} public void setVegetarianOnly(Boolean v){vegetarianOnly=v;}
    public String getMode(){return mode;} public void setMode(String v){mode=v;}
}
