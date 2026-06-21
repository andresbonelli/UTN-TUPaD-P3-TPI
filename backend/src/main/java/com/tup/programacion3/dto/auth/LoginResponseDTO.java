package com.tup.programacion3.dto.auth;

public record LoginResponseDTO(
        String access_token,
        Long expires_in,
        String token_type,
        String scope
) {
}