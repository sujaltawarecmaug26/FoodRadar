package com.cdac.dto;
import com.cdac.service.InputRules;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;
public class LoginRequest {
    @NotNull(message=InputRules.EMAIL_ERROR)
    @Pattern(regexp=InputRules.EMAIL, message=InputRules.EMAIL_ERROR)
    private String email;
    @NotBlank private String password;
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPassword(){return password;} public void setPassword(String v){password=v;}
}
