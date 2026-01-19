package com.cabinetmedical.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/debug")
public class DebugController {

    @GetMapping("/auth-info")
    public Map<String, Object> getAuthInfo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        return Map.of(
                "authenticated", auth.isAuthenticated(),
                "name", auth.getName(),
                "authorities", auth.getAuthorities().toString(),
                "principal", auth.getPrincipal().toString()
        );
    }

    @GetMapping("/test-role")
    @PreAuthorize("hasRole('SECRETARY')")
    public String testAdminRole() {
        return "You have SECRETARY role!";
    }

    @GetMapping("/test-any-role")
    @PreAuthorize("hasAnyRole('SECRETARY', 'DOCTOR', 'PATIENT')")
    public String testAnyRole() {
        return "You have one of the required roles!";
    }
}