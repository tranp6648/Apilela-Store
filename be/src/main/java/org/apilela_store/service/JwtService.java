package org.apilela_store.service;

import io.jsonwebtoken.Claims;

public interface JwtService {

    String generateAccessToken(String email,Long userId,String role);

    String generateRefreshToken(String email,Long userId,String role);

    Claims extractClaims(String token);

    Long getAccessExpiration();
    Long getRefreshExpiration();
}
