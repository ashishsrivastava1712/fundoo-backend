package com.fundoo.notes.config;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : PasswordConfigTest
 * Description : Tests PasswordConfig BCrypt PasswordEncoder
 *               bean creation and hashing behavior.
 * Author      : Ashish Srivastava
 * Date        : 14/11/2026
 */

class PasswordConfigTest {

    private final PasswordConfig config = new PasswordConfig();

    @Test
    void shouldCreateBCryptPasswordEncoderBean() {
        PasswordEncoder encoder = config.passwordEncoder();

        assertNotNull(encoder);
        assertInstanceOf(BCryptPasswordEncoder.class, encoder);
        assertTrue(PasswordConfig.class.isAnnotationPresent(Configuration.class));
    }

    @Test
    void shouldEncodeAndMatchPasswordsUsingBCrypt() {
        PasswordEncoder encoder = config.passwordEncoder();

        String encoded = encoder.encode("SecretPass123");

        assertNotNull(encoded);
        assertNotEquals("SecretPass123", encoded);
        assertTrue(encoder.matches("SecretPass123", encoded));
        assertFalse(encoder.matches("WrongPass123", encoded));
    }
}
