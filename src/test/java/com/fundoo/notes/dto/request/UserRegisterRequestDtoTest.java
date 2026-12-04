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
 * Class Name  : UserRegisterRequestDtoTest
 * Description : Tests UserRegisterRequestDto getters, setters,
 *               and Jakarta Validation constraints.
 * Author      : Ashish Srivastava
 * Date        : 14/11/2026
 */

class UserRegisterRequestDtoTest {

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
    void shouldStoreFieldsAndPassValidationForValidUser() {
        UserRegisterRequestDto dto = new UserRegisterRequestDto();
        dto.setFirstName("Ashish");
        dto.setEmail("ashish@example.com");
        dto.setPassword("Password123");

        assertEquals("Ashish", dto.getFirstName());
        assertEquals("ashish@example.com", dto.getEmail());
        assertEquals("Password123", dto.getPassword());
        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankFirstNameEmailAndPassword() {
        UserRegisterRequestDto dto = new UserRegisterRequestDto();
        dto.setFirstName(" ");
        dto.setEmail("");
        dto.setPassword(" ");

        Set<ConstraintViolation<UserRegisterRequestDto>> violations = validator.validate(dto);
        assertEquals(3, violations.size());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("First name is required")));
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Email is required")));
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Password is required")));
    }

    @Test
    void shouldRejectInvalidEmailFormat() {
        UserRegisterRequestDto dto = new UserRegisterRequestDto();
        dto.setFirstName("Ashish");
        dto.setEmail("invalid-email");
        dto.setPassword("Password123");

        Set<ConstraintViolation<UserRegisterRequestDto>> violations = validator.validate(dto);
        assertEquals(1, violations.size());
        assertEquals("Enter a valid email", violations.iterator().next().getMessage());
    }
}
