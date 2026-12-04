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
 * Class Name  : NoteRequestDtoTest
 * Description : Tests NoteRequestDto constructors, getters, setters,
 *               and Jakarta Validation constraints.
 * Author      : Ashish Srivastava
 * Date        : 14/11/2026
 */

class NoteRequestDtoTest {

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
    void shouldCreateUsingParameterizedConstructorAndSetColor() {
        NoteRequestDto dto = new NoteRequestDto("Java Notes", "Streams and Lambdas");
        dto.setColor("#FFF475");

        assertEquals("Java Notes", dto.getTitle());
        assertEquals("Streams and Lambdas", dto.getDescription());
        assertEquals("#FFF475", dto.getColor());
        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldAcceptNullDescriptionAndColor() {
        NoteRequestDto dto = new NoteRequestDto();
        dto.setTitle("Minimal Note");

        assertNull(dto.getDescription());
        assertNull(dto.getColor());
        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankOrOversizedTitle() {
        NoteRequestDto blankDto = new NoteRequestDto();
        blankDto.setTitle("  ");
        Set<ConstraintViolation<NoteRequestDto>> blankViolations = validator.validate(blankDto);
        assertTrue(blankViolations.stream().anyMatch(
                v -> v.getMessage().equals("Note title is required")));

        NoteRequestDto longTitleDto = new NoteRequestDto();
        longTitleDto.setTitle("T".repeat(256));
        Set<ConstraintViolation<NoteRequestDto>> longViolations = validator.validate(longTitleDto);
        assertTrue(longViolations.stream().anyMatch(
                v -> v.getMessage().equals("Title must be at most 255 characters")));
    }

    @Test
    void shouldRejectOversizedDescriptionAndColor() {
        NoteRequestDto dto = new NoteRequestDto();
        dto.setTitle("Valid Title");
        dto.setDescription("D".repeat(5001));
        dto.setColor("#12345678901234567890");

        Set<ConstraintViolation<NoteRequestDto>> violations = validator.validate(dto);
        assertEquals(2, violations.size());
        assertTrue(violations.stream().anyMatch(
                v -> v.getMessage().equals("Description must be at most 5000 characters")));
        assertTrue(violations.stream().anyMatch(
                v -> v.getMessage().equals("Colour must be at most 20 characters")));
    }
}
