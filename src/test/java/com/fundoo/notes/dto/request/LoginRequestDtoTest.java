package com.fundoo.notes.dto.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : LoginRequestDtoTest
 * Description : Tests LoginRequestDto getters, setters, and
 *               Jakarta Validation constraints.
 * Author      : Ashish Srivastava
 * Date        : 14/11/2026
 */

class LoginRequestDtoTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void shouldStoreFieldsAndPassValidationForValidCredentials() {
        LoginRequestDto dto = new LoginRequestDto();
        dto.setEmail("ashish@example.com");
        dto.setPassword("Secret123");

        assertEquals("ashish@example.com", dto.getEmail());
        assertEquals("Secret123", dto.getPassword());
        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankAndInvalidEmail() {
        LoginRequestDto blankEmailDto = new LoginRequestDto();
        blankEmailDto.setEmail("");
        blankEmailDto.setPassword("Secret123");

        Set<ConstraintViolation<LoginRequestDto>> blankViolations = validator.validate(blankEmailDto);
        assertTrue(blankViolations.stream().anyMatch(v -> v.getMessage().equals("Email is required")));

        LoginRequestDto invalidEmailDto = new LoginRequestDto();
        invalidEmailDto.setEmail("invalid-email");
        invalidEmailDto.setPassword("Secret123");

        Set<ConstraintViolation<LoginRequestDto>> formatViolations = validator.validate(invalidEmailDto);
        assertTrue(formatViolations.stream().anyMatch(v -> v.getMessage().equals("Enter a valid email")));
    }

    @Test
    void shouldRejectBlankPassword() {
        LoginRequestDto dto = new LoginRequestDto();
        dto.setEmail("ashish@example.com");
        dto.setPassword(" ");

        Set<ConstraintViolation<LoginRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Password is required")));
    }
}
