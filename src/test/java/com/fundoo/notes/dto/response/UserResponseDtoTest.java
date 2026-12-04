package com.fundoo.notes.dto.response;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : UserResponseDtoTest
 * Description : Tests UserResponseDto constructors, getters, and setters.
 * Author      : Ashish Srivastava
 * Date        : 14/11/2026
 */

class UserResponseDtoTest {

    @Test
    void shouldInitializeViaParameterizedConstructor() {
        UserResponseDto dto = new UserResponseDto(1L, "Ashish", "ashish@example.com");

        assertEquals(1L, dto.getId());
        assertEquals("Ashish", dto.getFirstName());
        assertEquals("ashish@example.com", dto.getEmail());
    }

    @Test
    void shouldSupportDefaultConstructorAndSetters() {
        UserResponseDto dto = new UserResponseDto();

        assertNull(dto.getId());
        assertNull(dto.getFirstName());
        assertNull(dto.getEmail());

        dto.setId(7L);
        dto.setFirstName("Rahul");
        dto.setEmail("rahul@example.com");

        assertEquals(7L, dto.getId());
        assertEquals("Rahul", dto.getFirstName());
        assertEquals("rahul@example.com", dto.getEmail());
    }
}
