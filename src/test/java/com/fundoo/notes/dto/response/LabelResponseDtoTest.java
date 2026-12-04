package com.fundoo.notes.dto.response;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : LabelResponseDtoTest
 * Description : Tests LabelResponseDto constructors, getters, and setters.
 * Author      : Ashish Srivastava
 * Date        : 27/11/2026
 */

class LabelResponseDtoTest {

    @Test
    void shouldInitializeViaParameterizedConstructor() {
        LabelResponseDto dto = new LabelResponseDto(1L, "Work");

        assertEquals(1L, dto.getId());
        assertEquals("Work", dto.getName());
    }

    @Test
    void shouldSupportDefaultConstructorAndSetters() {
        LabelResponseDto dto = new LabelResponseDto();

        assertNull(dto.getId());
        assertNull(dto.getName());

        dto.setId(2L);
        dto.setName("Personal");

        assertEquals(2L, dto.getId());
        assertEquals("Personal", dto.getName());
    }
}
