/*
 * Class Name  : EmailServiceTest
 * Description : Verifies the EmailService interface contract and implementation binding.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service;

import com.fundoo.notes.service.impl.EmailServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private EmailService emailService;

    @Test
    void shouldBeInterfaceImplementedByEmailServiceImpl() {
        assertTrue(EmailService.class.isInterface());
        assertTrue(EmailService.class.isAssignableFrom(EmailServiceImpl.class));
    }

    @Test
    void shouldSupportAllEmailContractOperations() {
        emailService.sendEmail("user@example.com", "Subject", "<p>Body</p>");
        emailService.sendOtpEmail("user@example.com", "654321");
        emailService.sendWelcomeEmail("user@example.com", "Ashish");
        emailService.sendVerificationEmail(
                "user@example.com",
                "Ashish",
                "http://localhost:5173/verify-email?token=abc"
        );

        verify(emailService).sendEmail("user@example.com", "Subject", "<p>Body</p>");
        verify(emailService).sendOtpEmail("user@example.com", "654321");
        verify(emailService).sendWelcomeEmail("user@example.com", "Ashish");
        verify(emailService).sendVerificationEmail(
                "user@example.com",
                "Ashish",
                "http://localhost:5173/verify-email?token=abc"
        );
    }
}
