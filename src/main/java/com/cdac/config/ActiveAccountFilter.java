package com.cdac.config;

import com.cdac.service.CustomUserDetailsService;
import com.cdac.service.CustomUserDetailsService.AccountPrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** Invalidate a browser login when the account changes or is removed. */
public class ActiveAccountFilter extends OncePerRequestFilter {
    private final CustomUserDetailsService users;

    public ActiveAccountFilter(CustomUserDetailsService users) {
        this.users = users;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/css/") || path.startsWith("/js/")
                || path.startsWith("/vendor/") || path.startsWith("/images/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AccountPrincipal previous) {
            boolean stillValid;
            try {
                var current = users.loadUserByUsername(previous.getUsername());
                stillValid = current.isEnabled() && current.getAccountVersion().equals(previous.getAccountVersion());
            } catch (UsernameNotFoundException ex) {
                stillValid = false;
            }
            if (!stillValid) {
                new SecurityContextLogoutHandler().logout(request, response, auth);
                response.sendRedirect(request.getContextPath() + "/login?changed");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
