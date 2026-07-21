package com.company.employee.security;

public class JwtTokenProviderPlaceholder {
    
    public String generateToken(String username) {
        return "mock-jwt-token";
    }

    public boolean validateToken(String token) {
        return true;
    }
}
