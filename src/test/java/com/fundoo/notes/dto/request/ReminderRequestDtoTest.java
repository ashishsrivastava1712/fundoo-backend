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
 * Class Name  : ReminderRequestDtoTest
 * Description : Tests ReminderRequestDto getters, setters, and
 *               Jakarta Validation constraints.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

class ReminderRequestDtoTest {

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
    void shouldAcceptValidNoteIdAndFutureReminderTime() {
        LocalDateTime futureTime = LocalDateTime.now().plusHours(2);
        ReminderRequestDto dto = new ReminderRequestDto();
        dto.setNoteId(10L);
        dto.setReminderTime(futureTime);

        assertEquals(10L, dto.getNoteId());
        assertEquals(futureTime, dto.getReminderTime());
        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectNullNoteIdAndNullReminderTime() {
        ReminderRequestDto dto = new ReminderRequestDto();

        Set<ConstraintViolation<ReminderRequestDto>> violations = validator.validate(dto);
        assertEquals(2, violations.size());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Note ID is required")));
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Reminder time is required")));
    }

    @Test
    void shouldRejectPastReminderTime() {
        ReminderRequestDto dto = new ReminderRequestDto();
        dto.setNoteId(10L);
        dto.setReminderTime(LocalDateTime.now().minusMinutes(5));

        Set<ConstraintViolation<ReminderRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(
                v -> v.getMessage().equals("Reminder time must be in the future")));
    }
}
