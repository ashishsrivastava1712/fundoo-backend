package com.fundoo.notes.dto.response;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : ApiErrorResponseDtoTest
 * Description : Tests ApiErrorResponseDto constructors, getters,
 *               and setters.
 * Author      : Ashish Srivastava
 * Date        : 14/11/2026
 */

class ApiErrorResponseDtoTest {

    @Test
    void shouldInitializeAllFieldsViaParameterizedConstructor() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 4, 12, 0);
        Map<String, String> validationErrors = Map.of("email", "Enter a valid email");

        ApiErrorResponseDto dto = new ApiErrorResponseDto(
                now,
                400,
                "Bad Request",
                "Validation failed",
                "/api/users/register",
                validationErrors
        );

        assertEquals(now, dto.getTimestamp());
        assertEquals(400, dto.getStatus());
        assertEquals("Bad Request", dto.getError());
        assertEquals("Validation failed", dto.getMessage());
        assertEquals("/api/users/register", dto.getPath());
        assertEquals(validationErrors, dto.getValidationErrors());
    }

    @Test
    void shouldSupportDefaultConstructorAndSetters() {
        ApiErrorResponseDto dto = new ApiErrorResponseDto();

        assertNull(dto.getTimestamp());
        assertEquals(0, dto.getStatus());
        assertNull(dto.getError());
        assertNull(dto.getMessage());
        assertNull(dto.getPath());
        assertNull(dto.getValidationErrors());

        LocalDateTime now = LocalDateTime.of(2026, 12, 4, 15, 30);
        Map<String, String> errors = Map.of("title", "Note title is required");

        dto.setTimestamp(now);
        dto.setStatus(404);
        dto.setError("Not Found");
        dto.setMessage("Note not found");
        dto.setPath("/api/notes/99");
        dto.setValidationErrors(errors);

        assertEquals(now, dto.getTimestamp());
        assertEquals(404, dto.getStatus());
        assertEquals("Not Found", dto.getError());
        assertEquals("Note not found", dto.getMessage());
        assertEquals("/api/notes/99", dto.getPath());
        assertEquals(errors, dto.getValidationErrors());
    }
}
