package com.cdac.dto;
import com.cdac.service.InputRules;
import jakarta.validation.constraints.*;
public class RegisterRequest {
    @NotNull(message=InputRules.NAME_ERROR)
    @Size(max=100, message=InputRules.NAME_ERROR)
    @Pattern(regexp=InputRules.NAME, message=InputRules.NAME_ERROR)
    private String name;
    @NotNull(message=InputRules.EMAIL_ERROR)
    @Pattern(regexp=InputRules.EMAIL, message=InputRules.EMAIL_ERROR)
    private String email;
    @NotBlank @Size(min=8,max=72) private String password;
    @NotBlank private String confirmPassword;
    public String getName(){return name;} public void setName(String v){name=InputRules.normalize(v);}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPassword(){return password;} public void setPassword(String v){password=v;}
    public String getConfirmPassword(){return confirmPassword;} public void setConfirmPassword(String v){confirmPassword=v;}
}
