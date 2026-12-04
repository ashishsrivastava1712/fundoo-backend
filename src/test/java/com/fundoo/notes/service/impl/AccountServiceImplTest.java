/*
 * Class Name  : AccountServiceImplTest
 * Description : Unit tests for AccountServiceImpl covering profile lookup,
 *               Redis-backed JWT logout and OTP password recovery.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service.impl;

import com.fundoo.notes.dto.request.ResetPasswordRequestDto;
import com.fundoo.notes.dto.response.UserResponseDto;
import com.fundoo.notes.entity.User;
import com.fundoo.notes.exception.InvalidCredentialsException;
import com.fundoo.notes.repository.UserRepository;
import com.fundoo.notes.service.EmailService;
import com.fundoo.notes.service.OtpService;
import com.fundoo.notes.service.PasswordService;
import com.fundoo.notes.service.RedisService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AuthenticatedUserResolver userResolver;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OtpService otpService;

    @Mock
    private PasswordService passwordService;

    @Mock
    private RedisService redisService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private AccountServiceImpl accountService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(accountService, "tokenExpirationSeconds", 3600L);
    }

    @Test
    void shouldGetCurrentUserSuccessfully() {
        User user = new User("Ashish", "ashish@example.com", "encoded");
        user.setId(1L);
        when(userResolver.resolve("Bearer valid.jwt")).thenReturn(user);

        UserResponseDto response = accountService.getCurrentUser("Bearer valid.jwt");

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Ashish", response.getFirstName());
        assertEquals("ashish@example.com", response.getEmail());
    }

    @Test
    void shouldLogoutAndBlacklistJwtInRedis() {
        User user = new User("Ashish", "ashish@example.com", "encoded");
        user.setId(1L);
        when(userResolver.resolve("Bearer valid.jwt")).thenReturn(user);
        when(userResolver.extractJwt("Bearer valid.jwt")).thenReturn("valid.jwt");

        accountService.logout("Bearer valid.jwt");

        verify(userResolver).resolve("Bearer valid.jwt");
        verify(redisService).save(
                AuthenticatedUserResolver.BLACKLIST_PREFIX + "valid.jwt",
                "logged-out",
                Duration.ofSeconds(3600L)
        );
    }

    @Test
    void shouldGenerateAndSendOtpOnForgotPasswordForExistingUser() {
        User user = new User("Ashish", "ashish@example.com", "encoded");
        when(userRepository.findByEmail("ashish@example.com")).thenReturn(Optional.of(user));
        when(otpService.generateOtp("ashish@example.com")).thenReturn("654321");

        accountService.forgotPassword("ashish@example.com");

        verify(otpService).generateOtp("ashish@example.com");
        verify(emailService).sendOtpEmail("ashish@example.com", "654321");
    }

    @Test
    void shouldDoNothingOnForgotPasswordForUnknownEmail() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        accountService.forgotPassword("unknown@example.com");

        verify(otpService, never()).generateOtp(anyString());
        verify(emailService, never()).sendOtpEmail(anyString(), anyString());
    }

    @Test
    void shouldResetPasswordSuccessfully() {
        User user = new User("Ashish", "ashish@example.com", "oldHash");
        user.setId(1L);

        ResetPasswordRequestDto request = new ResetPasswordRequestDto();
        request.setEmail("ashish@example.com");
        request.setOtp("123456");
        request.setNewPassword("newSecret123");

        when(userRepository.findByEmail("ashish@example.com")).thenReturn(Optional.of(user));
        when(otpService.verifyOtp("ashish@example.com", "123456")).thenReturn(true);
        when(passwordService.encodePassword("newSecret123")).thenReturn("newEncodedHash");

        accountService.resetPassword(request);

        assertEquals("newEncodedHash", user.getPassword());
        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowInvalidCredentialsWhenResetPasswordUserDoesNotExist() {
        ResetPasswordRequestDto request = new ResetPasswordRequestDto();
        request.setEmail("missing@example.com");
        request.setOtp("123456");
        request.setNewPassword("newSecret123");

        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> accountService.resetPassword(request));
        verify(otpService, never()).verifyOtp(anyString(), anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowInvalidCredentialsWhenResetPasswordOtpIsInvalid() {
        User user = new User("Ashish", "ashish@example.com", "oldHash");

        ResetPasswordRequestDto request = new ResetPasswordRequestDto();
        request.setEmail("ashish@example.com");
        request.setOtp("000000");
        request.setNewPassword("newSecret123");

        when(userRepository.findByEmail("ashish@example.com")).thenReturn(Optional.of(user));
        when(otpService.verifyOtp("ashish@example.com", "000000")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> accountService.resetPassword(request));
        verify(passwordService, never()).encodePassword(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
}
