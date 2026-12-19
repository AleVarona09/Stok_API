package com.stock_api.stok_api;
import com.stock_api.stok_api.auth.AuthService;
import com.stock_api.stok_api.auth.LoginRequest;
import com.stock_api.stok_api.common.UnauthorizedException;
import com.stock_api.stok_api.user.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class AuthFlowTest extends IntegrationTestBase {

    @Autowired
    AuthService authService;
    @Autowired
    UserService userService;
    @Autowired
    UserRepository users;
    @Autowired
    PasswordEncoder encoder;

    private User user;
    private String email;

    @BeforeEach
    void createUser() {
        email = "u-" + UUID.randomUUID() + "@test.local";
        user = users.save(new User(email, encoder.encode("Password123"), Role.USER));
    }

    @Test
    void loginCorrectoDevuelveTokens() {
        var r = authService.login(new LoginRequest(email, "Password123"));
        assertThat(r.accessToken()).isNotBlank();
        assertThat(r.refreshToken()).isNotBlank();
    }

    @Test
    void loginConClaveIncorrectaFalla() {
        assertThatThrownBy(() -> authService.login(new LoginRequest(email, "mala")))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void refreshRotaYElTokenViejoDejaDeServir() {
        var first = authService.login(new LoginRequest(email, "Password123"));
        var second = authService.refresh(first.refreshToken());
        assertThat(second.refreshToken()).isNotEqualTo(first.refreshToken());
        assertThatThrownBy(() -> authService.refresh(first.refreshToken()))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void reutilizarUnTokenViejoRevocaTambienElNuevo() {
        var first = authService.login(new LoginRequest(email, "Password123"));
        var second = authService.refresh(first.refreshToken());
        assertThatThrownBy(() -> authService.refresh(first.refreshToken()))
                .isInstanceOf(UnauthorizedException.class);
        assertThatThrownBy(() -> authService.refresh(second.refreshToken()))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void logoutInvalidaElRefreshToken() {
        var r = authService.login(new LoginRequest(email, "Password123"));
        authService.logout(r.refreshToken());
        assertThatThrownBy(() -> authService.refresh(r.refreshToken()))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void cambiarElRolCierraLasSesiones() {
        var r = authService.login(new LoginRequest(email, "Password123"));
        userService.changeRole(user.getId(), Role.MANAGER);
        assertThatThrownBy(() -> authService.refresh(r.refreshToken()))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void cambiarLaClaveCierraLasSesiones() {
        var r = authService.login(new LoginRequest(email, "Password123"));
        userService.changePassword(email, new ChangePasswordRequest("Password123", "OtraClave456"));
        assertThatThrownBy(() -> authService.refresh(r.refreshToken()))
                .isInstanceOf(UnauthorizedException.class);
    }
}