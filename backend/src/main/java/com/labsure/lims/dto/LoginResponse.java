package com.labsure.lims.dto;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresIn,
        UserDto user
) {}
