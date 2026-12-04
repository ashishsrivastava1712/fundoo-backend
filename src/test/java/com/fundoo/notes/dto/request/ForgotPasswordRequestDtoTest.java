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
 * Class Name  : ForgotPasswordRequestDtoTest
 * Description : Tests ForgotPasswordRequestDto getters, setters,
 *               and Jakarta Validation constraints.
 * Author      : Ashish Srivastava
 * Date        : 27/11/2026
 */

class ForgotPasswordRequestDtoTest {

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
    void shouldAcceptValidEmail() {
        ForgotPasswordRequestDto dto = new ForgotPasswordRequestDto();
        dto.setEmail("ashish@example.com");

        assertEquals("ashish@example.com", dto.getEmail());
        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankEmail() {
        ForgotPasswordRequestDto dto = new ForgotPasswordRequestDto();
        dto.setEmail("   ");

        Set<ConstraintViolation<ForgotPasswordRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Email is required")));
    }

    @Test
    void shouldRejectInvalidEmailFormat() {
        ForgotPasswordRequestDto dto = new ForgotPasswordRequestDto();
        dto.setEmail("not-an-email");

        Set<ConstraintViolation<ForgotPasswordRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Enter a valid email")));
    }
}
