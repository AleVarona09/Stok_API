package com.stock_api.stok_api.user;

import com.stock_api.stok_api.common.ConflictException;
import com.stock_api.stok_api.common.NotFoundException;
import com.stock_api.stok_api.product.Product;
import com.stock_api.stok_api.product.ProductResponse;
import jakarta.validation.Valid;
import jdk.dynalink.linker.LinkerServices;
import org.jspecify.annotations.NonNull;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse create(UserRequest userRequest) {
        String normalizedEmail = getNormalizedEmail(userRequest.email());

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

    @Transactional
    public void delete(String email){

        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new NotFoundException("El usuario con email: " + email +" no existe."));

        userRepository.delete(user);
    }

    @Transactional
    public void changePassword(ChangePasswordRequest changePasswordRequest) {
        String normalizedEmail = getNormalizedEmail(changePasswordRequest.email());

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new NotFoundException("No existe ningun usuario con el email: " + normalizedEmail + "."));

        if (passwordEncoder.matches(changePasswordRequest.currentPassword(), user.getPasswordHash())) {
            user.setPasswordHash(passwordEncoder.encode(changePasswordRequest.newPassword()));
        } else {
            throw new ConflictException("La contraseña actual no es correcta.");
        }
    }

    public List<UserResponse> listUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public void changeRole(String email, String role) {

        String normalizedEmail = getNormalizedEmail(email);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new NotFoundException("No existe ningun usuario con el email: " + normalizedEmail));

        Role newRole;

        try {
            newRole = Role.valueOf(role.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ConflictException("El rol proporcionado no es válido: " + role);
        }

        user.setRole(newRole);
    }

    private static String getNormalizedEmail(String changePasswordRequest) {
        return changePasswordRequest.trim().toLowerCase(Locale.ROOT);
    }
}
