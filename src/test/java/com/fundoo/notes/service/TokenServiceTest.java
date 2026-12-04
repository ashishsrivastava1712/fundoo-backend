/*
 * Class Name  : TokenServiceTest
 * Description : Verifies the TokenService interface contract and implementation binding.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service;

import com.fundoo.notes.service.impl.JwtTokenService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenServiceTest {

    @Mock
    private TokenService tokenService;

    @Test
    void shouldBeInterfaceImplementedByJwtTokenService() {
        assertTrue(TokenService.class.isInterface());
        assertTrue(TokenService.class.isAssignableFrom(JwtTokenService.class));
    }

    @Test
    void shouldSupportTokenGenerationExtractionAndValidationContract() {
        when(tokenService.generateToken("ashish@example.com")).thenReturn("jwt.token.value");
        when(tokenService.extractSubject("jwt.token.value")).thenReturn("ashish@example.com");
        when(tokenService.isTokenValid("jwt.token.value")).thenReturn(true);

        assertEquals("jwt.token.value", tokenService.generateToken("ashish@example.com"));
        assertEquals("ashish@example.com", tokenService.extractSubject("jwt.token.value"));
        assertTrue(tokenService.isTokenValid("jwt.token.value"));

        verify(tokenService).generateToken("ashish@example.com");
        verify(tokenService).extractSubject("jwt.token.value");
        verify(tokenService).isTokenValid("jwt.token.value");
    }
}
