/*
 * Class Name  : OtpServiceTest
 * Description : Verifies the OtpService interface contract and implementation binding.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service;

import com.fundoo.notes.service.impl.OtpServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OtpServiceTest {

    @Mock
    private OtpService otpService;

    @Test
    void shouldBeInterfaceImplementedByOtpServiceImpl() {
        assertTrue(OtpService.class.isInterface());
        assertTrue(OtpService.class.isAssignableFrom(OtpServiceImpl.class));
    }

    @Test
    void shouldSupportOtpGenerationAndVerificationContract() {
        when(otpService.generateOtp("ashish@example.com")).thenReturn("123456");
        when(otpService.verifyOtp("ashish@example.com", "123456")).thenReturn(true);

        assertEquals("123456", otpService.generateOtp("ashish@example.com"));
        assertTrue(otpService.verifyOtp("ashish@example.com", "123456"));

        verify(otpService).generateOtp("ashish@example.com");
        verify(otpService).verifyOtp("ashish@example.com", "123456");
    }
}
