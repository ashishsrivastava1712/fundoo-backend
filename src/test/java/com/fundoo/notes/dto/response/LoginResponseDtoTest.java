package com.fundoo.notes.dto.response;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : LoginResponseDtoTest
 * Description : Tests LoginResponseDto constructors, getters, and setters.
 * Author      : Ashish Srivastava
 * Date        : 14/11/2026
 */

class LoginResponseDtoTest {

    @Test
    void shouldInitializeViaParameterizedConstructor() {
        LoginResponseDto dto = new LoginResponseDto("jwt.token.value", "Login successful");

        assertEquals("jwt.token.value", dto.getToken());
        assertEquals("Login successful", dto.getMessage());
    }

    @Test
    void shouldSupportDefaultConstructorAndSetters() {
        LoginResponseDto dto = new LoginResponseDto();

        assertNull(dto.getToken());
        assertNull(dto.getMessage());

        dto.setToken("refreshed.jwt.token");
        dto.setMessage("Authenticated");

        assertEquals("refreshed.jwt.token", dto.getToken());
        assertEquals("Authenticated", dto.getMessage());
    }
}
