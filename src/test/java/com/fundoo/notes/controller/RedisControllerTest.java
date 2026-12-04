package com.fundoo.notes.controller;

import com.fundoo.notes.service.OtpService;
import com.fundoo.notes.service.RedisService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
 * Class Name  : RedisControllerTest
 * Description : Tests Redis key-value and OTP generation/verification
 *               endpoints exposed by RedisController.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

@ExtendWith(MockitoExtension.class)
class RedisControllerTest {

    @Mock
    private RedisService redisService;

    @Mock
    private OtpService otpService;

    @InjectMocks
    private RedisController redisController;

    @Test
    void shouldSaveKeyValueWithTenMinuteTtl() {
        ResponseEntity<Map<String, String>> response =
                redisController.save("session:1", "active");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Data saved successfully", response.getBody().get("message"));
        verify(redisService).save("session:1", "active", Duration.ofMinutes(10));
    }

    @Test
    void shouldReturnOkWhenKeyExistsInRedis() {
        when(redisService.get("session:1")).thenReturn("active");

        ResponseEntity<Map<String, Object>> response = redisController.get("session:1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("session:1", response.getBody().get("key"));
        assertEquals("active", response.getBody().get("value"));
    }

    @Test
    void shouldReturnNotFoundWhenKeyDoesNotExistInRedis() {
        when(redisService.get("missing")).thenReturn(null);

        ResponseEntity<Map<String, Object>> response = redisController.get("missing");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void shouldDeleteKeyFromRedis() {
        ResponseEntity<Map<String, String>> response = redisController.delete("session:1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Data deleted successfully", response.getBody().get("message"));
        verify(redisService).delete("session:1");
    }

    @Test
    void shouldGenerateOtpForEmail() {
        when(otpService.generateOtp("ashish@example.com")).thenReturn("654321");

        ResponseEntity<Map<String, String>> response =
                redisController.generateOtp("ashish@example.com");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("ashish@example.com", response.getBody().get("email"));
        assertEquals("654321", response.getBody().get("otp"));
    }

    @Test
    void shouldReturnOkWhenOtpVerificationSucceeds() {
        when(otpService.verifyOtp("ashish@example.com", "654321")).thenReturn(true);

        ResponseEntity<Map<String, String>> response =
                redisController.verifyOtp("ashish@example.com", "654321");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("OTP verified successfully", response.getBody().get("message"));
    }

    @Test
    void shouldReturnBadRequestWhenOtpVerificationFails() {
        when(otpService.verifyOtp("ashish@example.com", "000000")).thenReturn(false);

        ResponseEntity<Map<String, String>> response =
                redisController.verifyOtp("ashish@example.com", "000000");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid or expired OTP", response.getBody().get("message"));
    }
}
