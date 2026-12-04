package com.fundoo.notes.dto.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : ReminderUpdateRequestDtoTest
 * Description : Tests ReminderUpdateRequestDto getter, setter,
 *               and Jakarta Validation constraints.
 * Author      : Ashish Srivastava
 * Date        : 27/11/2026
 */

class ReminderUpdateRequestDtoTest {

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
    void shouldAcceptFutureReminderTime() {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1);
        ReminderUpdateRequestDto dto = new ReminderUpdateRequestDto();
        dto.setReminderTime(futureTime);

        assertEquals(futureTime, dto.getReminderTime());
        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectNullReminderTime() {
        ReminderUpdateRequestDto dto = new ReminderUpdateRequestDto();

        Set<ConstraintViolation<ReminderUpdateRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(
                v -> v.getMessage().equals("Reminder time is required")));
    }

    @Test
    void shouldRejectPastReminderTime() {
        ReminderUpdateRequestDto dto = new ReminderUpdateRequestDto();
        dto.setReminderTime(LocalDateTime.now().minusHours(1));

        Set<ConstraintViolation<ReminderUpdateRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(
                v -> v.getMessage().equals("Reminder time must be in the future")));
    }
}
