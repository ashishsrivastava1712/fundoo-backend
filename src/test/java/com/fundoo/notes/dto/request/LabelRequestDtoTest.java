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
 * Class Name  : LabelRequestDtoTest
 * Description : Tests LabelRequestDto getters, setters, and
 *               Jakarta Validation constraints.
 * Author      : Ashish Srivastava
 * Date        : 27/11/2026
 */

class LabelRequestDtoTest {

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
    void shouldAcceptValidLabelNameAtMaxLength() {
        String maxName = "L".repeat(50);
        LabelRequestDto dto = new LabelRequestDto();
        dto.setName(maxName);

        assertEquals(maxName, dto.getName());
        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankLabelName() {
        LabelRequestDto dto = new LabelRequestDto();
        dto.setName("   ");

        Set<ConstraintViolation<LabelRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Label name is required")));
    }

    @Test
    void shouldRejectLabelNameLongerThan50Characters() {
        LabelRequestDto dto = new LabelRequestDto();
        dto.setName("L".repeat(51));

        Set<ConstraintViolation<LabelRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(
                v -> v.getMessage().equals("Label name must be at most 50 characters")));
    }
}
