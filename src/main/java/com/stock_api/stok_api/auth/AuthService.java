package com.stock_api.stok_api.auth;

import com.stock_api.stok_api.common.UnauthorizedException;
import com.stock_api.stok_api.security.JwtService;
import com.stock_api.stok_api.security.SecurityProperties;
import com.stock_api.stok_api.security.TokenUtils;
import com.stock_api.stok_api.user.User;
import com.stock_api.stok_api.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SecurityProperties props;
    private final String dummyHash;

    public AuthService(UserRepository userRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       SecurityProperties props) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.props = props;
        this.dummyHash = passwordEncoder.encode("dummy-password-for-timing");
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        Optional<User> found = userRepository.findByEmail(email).filter(User::isEnabled);
        String hash = found.map(User::getPasswordHash).orElse(dummyHash);

        boolean passwordOk = passwordEncoder.matches(request.password(), hash);
        if (found.isEmpty() || !passwordOk) {
            throw new UnauthorizedException("Credenciales inválidas.");
        }

        User user = found.get();
        String rawRefresh = TokenUtils.newRawToken();
        refreshTokenRepository.save(new RefreshToken(
                user,
                TokenUtils.sha256Hex(rawRefresh),
                Instant.now().plus(props.jwt().refreshTtl())));

        return buildResponse(user, rawRefresh);
    }

    // noRollbackFor: si detectamos un token reutilizado, la revocación de sesiones NO debe deshacerse
    @Transactional(noRollbackFor = UnauthorizedException.class)
    public TokenResponse refresh(String rawToken) {
        Instant now = Instant.now();

        RefreshToken current = refreshTokenRepository.findByTokenHash(TokenUtils.sha256Hex(rawToken))
                .orElseThrow(() -> new UnauthorizedException("Refresh token inválido."));

        if (current.getRevokedAt() != null) {
            // Un token ya usado vuelve a presentarse: se cierran todas las sesiones de ese usuario
            refreshTokenRepository.revokeAllActiveByUserId(current.getUser().getId(), now);
            throw new UnauthorizedException("Refresh token inválido.");
        }

        if (!current.isActive(now) || !current.getUser().isEnabled()) {
            throw new UnauthorizedException("Refresh token inválido.");
        }

        String newRaw = TokenUtils.newRawToken();
        RefreshToken next = refreshTokenRepository.save(new RefreshToken(
                current.getUser(),
                TokenUtils.sha256Hex(newRaw),
                now.plus(props.jwt().refreshTtl())));

        current.revoke(now, next.getId());

        return buildResponse(current.getUser(), newRaw);
    }

    @Transactional
    public void logout(String rawToken) {
        refreshTokenRepository.findByTokenHash(TokenUtils.sha256Hex(rawToken))
                .filter(t -> t.getRevokedAt() == null)
                .ifPresent(t -> t.revoke(Instant.now(), null));
    }

    private TokenResponse buildResponse(User user, String rawRefresh) {
        return new TokenResponse(
                jwtService.generateAccessToken(user),
                rawRefresh,
                "Bearer",
                props.jwt().accessTtl().toSeconds());
    }
}