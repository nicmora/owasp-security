package pe.seek.owaspsecurity.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Utilidad de prueba para generar hashes BCrypt para las contraseñas iniciales.
 * No forma parte del POC final; sólo imprime por consola los hashes.
 */
class PasswordHashGeneratorTest {

    @Test
    void printBcryptHashes() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        String[] passwords = {"admin123", "user123"};
        for (String pwd : passwords) {
            String hash = encoder.encode(pwd);
            System.out.println("BCrypt(" + pwd + ")=" + hash);
        }
    }
}

