package com.stock_api.stok_api.user;

public record UserResponse(
        Long id, String email,
        Role role,
        boolean enabled
) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getEmail(), u.getRole(), u.isEnabled());
    }
}