/*
 * Class Name  : AuthenticatedUserResolverTest
 * Description : Unit tests for AuthenticatedUserResolver covering JWT extraction,
 *               token validation, Redis blacklist rejection and user lookup.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service.impl;

import com.fundoo.notes.entity.User;
import com.fundoo.notes.exception.InvalidCredentialsException;
import com.fundoo.notes.repository.UserRepository;
import com.fundoo.notes.service.RedisService;
import com.fundoo.notes.service.TokenService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticatedUserResolverTest {

    @Mock
    private TokenService tokenService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RedisService redisService;

    @InjectMocks
    private AuthenticatedUserResolver resolver;

    @Test
    void shouldExtractJwtFromBearerHeader() {
        assertEquals("abc.def.ghi", resolver.extractJwt("Bearer abc.def.ghi"));
        assertEquals("abc.def.ghi", resolver.extractJwt("Bearer   abc.def.ghi  "));
    }

    @Test
    void shouldExtractRawJwtWithoutBearerPrefix() {
        assertEquals("raw.jwt.token", resolver.extractJwt("  raw.jwt.token  "));
    }

    @Test
    void shouldThrowWhenAuthorizationHeaderIsNullOrBlank() {
        assertThrows(InvalidCredentialsException.class, () -> resolver.extractJwt(null));
        assertThrows(InvalidCredentialsException.class, () -> resolver.extractJwt("   "));
    }

    @Test
    void shouldResolveAuthenticatedUserSuccessfully() {
        User user = new User("Ashish", "ashish@example.com", "encoded");
        user.setId(5L);

        when(tokenService.isTokenValid("valid.jwt")).thenReturn(true);
        when(redisService.exists(AuthenticatedUserResolver.BLACKLIST_PREFIX + "valid.jwt"))
                .thenReturn(false);
        when(tokenService.extractSubject("valid.jwt")).thenReturn("ashish@example.com");
        when(userRepository.findByEmail("ashish@example.com")).thenReturn(Optional.of(user));

        User resolved = resolver.resolve("Bearer valid.jwt");

        assertNotNull(resolved);
        assertEquals(5L, resolved.getId());
        assertEquals("ashish@example.com", resolved.getEmail());
    }

    @Test
    void shouldRejectInvalidToken() {
        when(tokenService.isTokenValid("bad.jwt")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> resolver.resolve("Bearer bad.jwt"));
        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void shouldRejectBlacklistedToken() {
        when(tokenService.isTokenValid("loggedout.jwt")).thenReturn(true);
        when(redisService.exists(AuthenticatedUserResolver.BLACKLIST_PREFIX + "loggedout.jwt"))
                .thenReturn(true);

        assertThrows(InvalidCredentialsException.class, () -> resolver.resolve("Bearer loggedout.jwt"));
        verify(tokenService, never()).extractSubject(anyString());
        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void shouldRejectTokenWhenUserDoesNotExist() {
        when(tokenService.isTokenValid("orphan.jwt")).thenReturn(true);
        when(redisService.exists(AuthenticatedUserResolver.BLACKLIST_PREFIX + "orphan.jwt"))
                .thenReturn(false);
        when(tokenService.extractSubject("orphan.jwt")).thenReturn("ghost@example.com");
        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> resolver.resolve("Bearer orphan.jwt"));
    }
}
