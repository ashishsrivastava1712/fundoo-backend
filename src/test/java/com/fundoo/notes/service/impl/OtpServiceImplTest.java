/*
 * Class Name  : OtpServiceImplTest
 * Description : Unit tests for OtpServiceImpl verifying 6-digit OTP generation,
 *               Redis TTL persistence, verification and post-verification cleanup.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service.impl;

import com.fundoo.notes.service.RedisService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OtpServiceImplTest {

    @Mock
    private RedisService redisService;

    @InjectMocks
    private OtpServiceImpl otpService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(otpService, "otpExpiration", 300L);
    }

    @Test
    void shouldGenerateSixDigitOtpAndSaveInRedisWithExpiration() {
        String otp = otpService.generateOtp("ashish@example.com");

        assertNotNull(otp);
        assertTrue(otp.matches("\\d{6}"));
        verify(redisService).save(
                "OTP:ashish@example.com",
                otp,
                Duration.ofSeconds(300L)
        );
    }

    @Test
    void shouldVerifyMatchingOtpAndDeleteFromRedis() {
        when(redisService.get("OTP:ashish@example.com")).thenReturn("123456");

        boolean result = otpService.verifyOtp("ashish@example.com", "123456");

        assertTrue(result);
        verify(redisService).delete("OTP:ashish@example.com");
    }

    @Test
    void shouldReturnFalseWhenStoredOtpIsMissing() {
        when(redisService.get("OTP:ashish@example.com")).thenReturn(null);

        boolean result = otpService.verifyOtp("ashish@example.com", "123456");

        assertFalse(result);
        verify(redisService, never()).delete(anyString());
    }

    @Test
    void shouldReturnFalseWhenOtpDoesNotMatch() {
        when(redisService.get("OTP:ashish@example.com")).thenReturn("654321");

        boolean result = otpService.verifyOtp("ashish@example.com", "123456");

        assertFalse(result);
        verify(redisService, never()).delete(anyString());
    }
}
