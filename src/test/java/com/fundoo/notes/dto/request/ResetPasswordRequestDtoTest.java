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
 * Class Name  : ResetPasswordRequestDtoTest
 * Description : Tests ResetPasswordRequestDto getters, setters,
 *               and Jakarta Validation constraints.
 * Author      : Ashish Srivastava
 * Date        : 27/11/2026
 */

class ResetPasswordRequestDtoTest {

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
    void shouldAcceptValidResetPasswordRequest() {
        ResetPasswordRequestDto dto = new ResetPasswordRequestDto();
        dto.setEmail("ashish@example.com");
        dto.setOtp("123456");
        dto.setNewPassword("NewPass123");

        assertEquals("ashish@example.com", dto.getEmail());
        assertEquals("123456", dto.getOtp());
        assertEquals("NewPass123", dto.getNewPassword());
        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectInvalidOtpPattern() {
        ResetPasswordRequestDto shortOtp = new ResetPasswordRequestDto();
        shortOtp.setEmail("ashish@example.com");
        shortOtp.setOtp("12345");
        shortOtp.setNewPassword("NewPass123");

        Set<ConstraintViolation<ResetPasswordRequestDto>> violations = validator.validate(shortOtp);
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("OTP must be 6 digits")));

        ResetPasswordRequestDto alphaOtp = new ResetPasswordRequestDto();
        alphaOtp.setEmail("ashish@example.com");
        alphaOtp.setOtp("12ab56");
        alphaOtp.setNewPassword("NewPass123");

        assertTrue(validator.validate(alphaOtp).stream()
                .anyMatch(v -> v.getMessage().equals("OTP must be 6 digits")));
    }

    @Test
    void shouldRejectShortPasswordAndInvalidEmail() {
        ResetPasswordRequestDto dto = new ResetPasswordRequestDto();
        dto.setEmail("bad-email");
        dto.setOtp("123456");
        dto.setNewPassword("12345");

        Set<ConstraintViolation<ResetPasswordRequestDto>> violations = validator.validate(dto);
        assertEquals(2, violations.size());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Enter a valid email")));
        assertTrue(violations.stream().anyMatch(
                v -> v.getMessage().equals("Password must be at least 6 characters")));
    }

    @Test
    void shouldRejectAllBlankFields() {
        ResetPasswordRequestDto dto = new ResetPasswordRequestDto();
        dto.setEmail("");
        dto.setOtp("");
        dto.setNewPassword("");

        Set<ConstraintViolation<ResetPasswordRequestDto>> violations = validator.validate(dto);
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Email is required")));
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("OTP is required")));
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("New password is required")));
    }
}
