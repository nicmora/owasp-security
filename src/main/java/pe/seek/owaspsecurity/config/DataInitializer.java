package pe.seek.owaspsecurity.config;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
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
 * Contraseñas se leen de propiedades externalizadas y se codifican con BCrypt en runtime.
 */
@Component
@Profile({"default", "dev"})
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.admin.username:admin}")
    private String adminUsername;
    @Value("${app.security.admin.password:admin123}")
    private String adminPassword;

    @Value("${app.security.user.username:user}")
    private String userUsername;
    @Value("${app.security.user.password:user123}")
    private String userPassword;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername(adminUsername)) {
            userRepository.save(User.builder()
                    .username(adminUsername)
                    .password(passwordEncoder.encode(adminPassword))
                    .enabled(true)
                    .roles(Set.of(Role.ROLE_ADMIN))
                    .build());
            log.info("Admin creado: {}", adminUsername);
        }
        if (!userRepository.existsByUsername(userUsername)) {
            userRepository.save(User.builder()
                    .username(userUsername)
                    .password(passwordEncoder.encode(userPassword))
                    .enabled(true)
                    .roles(Set.of(Role.ROLE_USER))
                    .build());
            log.info("Usuario creado: {}", userUsername);
        }

        if (productRepository.count() == 0) {
            productRepository.save(Product.builder().name("Teclado").description("Mecánico").price(new BigDecimal("199.99")).build());
            productRepository.save(Product.builder().name("Mouse").description("Inalámbrico").price(new BigDecimal("99.99")).build());
            productRepository.save(Product.builder().name("Monitor").description("27" + " pulgadas").price(new BigDecimal("899.00")).build());
            log.info("Productos demo creados");
        }
    }
}

