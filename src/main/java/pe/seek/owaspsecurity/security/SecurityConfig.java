package pe.seek.owaspsecurity.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

/**
 * Configuración de Spring Security con:
 * - Autenticación HTTP Basic
 * - BCrypt para contraseñas
 * - CSRF con CookieCsrfTokenRepository (requerirá enviar header X-CSRF-TOKEN en métodos no-GET)
 * - Cabeceras de seguridad y RBAC por endpoint
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // CORS habilitado con configuración de CorsConfigurationSource
            .cors(Customizer.withDefaults())
            // Habilitamos CSRF con token en cookie accesible al cliente para SPAs.
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))
            // Autenticación Basic (simple para POC). En producción se prefiere OAuth2/JWT.
            .httpBasic(Customizer.withDefaults())
            // Sesión por defecto (STATEFUL) para que CSRF tenga efecto.
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
            // Autorización por rutas (RBAC)
            .authorizeHttpRequests(auth -> auth
                // Permitir preflights de CORS
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // Swagger / OpenAPI públicos
                .requestMatchers(
                        "/v3/api-docs",
                        "/v3/api-docs/**",
                        "/swagger-ui.html",
                        "/swagger-ui/**"
                ).permitAll()
                // Permitir health y raíz
                .requestMatchers("/", "/actuator/health").permitAll()
                // H2 console sólo en dev; se deja protegido pero mismo origen
                .requestMatchers("/h2-console/**").hasRole("ADMIN")
                // Lecturas accesibles para USER y ADMIN
                .requestMatchers(HttpMethod.GET, "/api/products/**").hasAnyRole("USER", "ADMIN")
                // Escrituras sólo ADMIN
                .requestMatchers(HttpMethod.POST, "/api/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")
                // El resto autenticado
                .anyRequest().authenticated()
            )
            // Cabeceras de seguridad básicas
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp
                    .policyDirectives("default-src 'self'; frame-ancestors 'self'"))
                .frameOptions(frame -> frame.sameOrigin())
                .referrerPolicy(ref -> ref.policy(org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
            );
        return http.build();
    }
}
