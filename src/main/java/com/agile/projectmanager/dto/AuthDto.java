package com.agile.projectmanager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDto {
    private AuthDto() {}

    public record RegisterRequest(@NotBlank String nom, @NotBlank @Email String email,
                                  @NotBlank @Size(min = 6, message = "6 caracteres minimum") String motDePasse) {}

    public record LoginRequest(@NotBlank String email, @NotBlank String motDePasse) {}

    public record TokenResponse(String token, Long userId, String nom, String email) {}

    public record UserResponse(Long id, String nom, String email) {}
}
