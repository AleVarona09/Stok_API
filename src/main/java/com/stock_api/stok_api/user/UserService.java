package com.stock_api.stok_api.user;

import com.stock_api.stok_api.auth.RefreshTokenRepository;
import com.stock_api.stok_api.common.ConflictException;
import com.stock_api.stok_api.common.NotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       RefreshTokenRepository refreshTokenRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public UserResponse create(UserRequest userRequest) {
        String normalizedEmail = normalize(userRequest.email());

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ConflictException("Ya existe un usuario con el email: " + normalizedEmail + ".");
        }

        User newUser = new User(
                normalizedEmail,
                passwordEncoder.encode(userRequest.password()),
                userRequest.role()
        );

        return UserResponse.from(userRepository.save(newUser));
    }

    public void changePassword(String email, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(normalize(email))
                .orElseThrow(() -> new NotFoundException("No existe el usuario."));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new ConflictException("La contraseña actual no es correcta.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));

        // Cierra todas las sesiones: los refresh tokens anteriores dejan de servir
        refreshTokenRepository.revokeAllActiveByUserId(user.getId(), Instant.now());
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    public void changeRole(Long id, Role newRole) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No existe el usuario " + id + "."));

        // No dejar el sistema sin ningún ADMIN activo
        if (user.getRole() == Role.ADMIN && newRole != Role.ADMIN
                && userRepository.countByRoleAndEnabledTrue(Role.ADMIN) <= 1) {
            throw new ConflictException("No puedes quitar el rol al último ADMIN activo.");
        }

        user.setRole(newRole);
        refreshTokenRepository.revokeAllActiveByUserId(user.getId(), Instant.now());
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}