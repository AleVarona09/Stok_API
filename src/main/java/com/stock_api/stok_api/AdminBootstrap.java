package com.stock_api.stok_api;

import com.stock_api.stok_api.security.SecurityProperties;
import com.stock_api.stok_api.user.Role;
import com.stock_api.stok_api.user.User;
import com.stock_api.stok_api.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class AdminBootstrap implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final SecurityProperties props;

    public AdminBootstrap(UserRepository users, PasswordEncoder encoder, SecurityProperties props) {
        this.users = users; this.encoder = encoder; this.props = props;
    }

    @Override
    public void run(ApplicationArguments args) {
        var admin = props.admin();
        if (admin == null || admin.email() == null || admin.email().isBlank()
                || admin.password() == null || admin.password().length() < 8) {
            log.warn("ADMIN_EMAIL/ADMIN_PASSWORD no definidos (o clave < 8): no se crea admin inicial.");
            return;
        }
        if (users.countByRoleAndEnabledTrue(Role.ADMIN) > 0) return;

        String email = admin.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) { log.warn("Ya existe {} y no es ADMIN activo.", email); return; }
        users.save(new User(email, encoder.encode(admin.password()), Role.ADMIN));
        log.info("Admin inicial creado: {}", email);
    }
}