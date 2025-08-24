package pe.seek.owaspsecurity.config;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pe.seek.owaspsecurity.model.Product;
import pe.seek.owaspsecurity.model.Role;
import pe.seek.owaspsecurity.model.User;
import pe.seek.owaspsecurity.repository.ProductRepository;
import pe.seek.owaspsecurity.repository.UserRepository;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Inicializa datos de ejemplo en desarrollo.
 * Usuarios por defecto se crean en H2 con contraseñas BCrypt.
 */
@Component
@Profile({"default", "dev"})
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Usuarios por defecto para entornos de desarrollo
        createUserIfNotExists("admin", "admin123", true, Set.of(Role.ROLE_ADMIN));
        createUserIfNotExists("user", "user123", true, Set.of(Role.ROLE_USER));

        // Productos demo
        if (productRepository.count() == 0) {
            productRepository.save(Product.builder().name("Teclado").description("Mecánico").price(new BigDecimal("199.99")).build());
            productRepository.save(Product.builder().name("Mouse").description("Inalámbrico").price(new BigDecimal("99.99")).build());
            productRepository.save(Product.builder().name("Monitor").description("27" + " pulgadas").price(new BigDecimal("899.00")).build());
            log.info("Productos demo creados");
        }
    }

    private void createUserIfNotExists(String username, String rawPassword, boolean enabled, Set<Role> roles) {
        if (!userRepository.existsByUsername(username)) {
            userRepository.save(User.builder()
                    .username(username)
                    .password(passwordEncoder.encode(rawPassword))
                    .enabled(enabled)
                    .roles(roles)
                    .build());
            log.info("Usuario creado: {} con roles {}", username, roles);
        }
    }
}
