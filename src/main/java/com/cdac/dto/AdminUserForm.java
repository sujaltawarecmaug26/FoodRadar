package com.cdac.dto;
import com.cdac.service.InputRules;
import com.cdac.entities.Role;
import jakarta.validation.constraints.*;
public class AdminUserForm {
    @NotNull(message=InputRules.NAME_ERROR)
    @Size(max=100, message=InputRules.NAME_ERROR)
    @Pattern(regexp=InputRules.NAME, message=InputRules.NAME_ERROR)
    private String name;
    @NotNull(message=InputRules.EMAIL_ERROR)
    @Pattern(regexp=InputRules.EMAIL, message=InputRules.EMAIL_ERROR)
    private String email;
    private String password;
    @NotNull private Role role = Role.USER;
    private boolean active = true;
    public String getName(){return name;} public void setName(String v){name=InputRules.normalize(v);}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPassword(){return password;} public void setPassword(String v){password=v;}
    public Role getRole(){return role;} public void setRole(Role v){role=v;}
    public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
}
