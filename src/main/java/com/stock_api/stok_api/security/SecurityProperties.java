package com.stock_api.stok_api.security;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(@Valid @NotNull Jwt jwt, Admin admin) {

    public record Jwt(
            @NotBlank @Size(min = 32) String secret,
            @NotNull Duration accessTtl,
            @NotNull Duration refreshTtl) {}

    public record Admin(String email, String password) {}
}