package com.cdac.controller;
import com.cdac.dto.LoginRequest;	
import com.cdac.service.JwtService;
import com.cdac.service.CustomUserDetailsService.AccountPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {
    private final AuthenticationManager authenticationManager; private final JwtService jwtService;
    @PostMapping("/login") public Map<String,String> login(@Valid @RequestBody LoginRequest request){
        Authentication auth;
        try { auth=authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(),request.getPassword())); }
        catch(AuthenticationException ex){ throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password."); }
        String role=auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).filter(a->a.startsWith("ROLE_")).findFirst().orElse("ROLE_USER").substring(5);
        return Map.of("token",jwtService.generateToken((AccountPrincipal) auth.getPrincipal(),role),"tokenType","Bearer","role",role);
    }
}
