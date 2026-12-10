package com.stock_api.stok_api.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest (
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank String currentPassword,
        @NotBlank @Size(min = 8, max = 72) String newPassword
){
}
