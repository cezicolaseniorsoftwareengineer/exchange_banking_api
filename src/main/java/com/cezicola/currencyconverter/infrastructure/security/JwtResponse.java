package com.cezicola.currencyconverter.infrastructure.security;

/**
 * JWT Authentication Response DTO
 */
public class JwtResponse {

    private final String jwttoken;

    public JwtResponse(String jwttoken) {
        this.jwttoken = jwttoken;
    }

    public String getToken() {
        return this.jwttoken;
    }
}