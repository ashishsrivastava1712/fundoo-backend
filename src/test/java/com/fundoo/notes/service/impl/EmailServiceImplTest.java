/*
 * Class Name  : EmailServiceImplTest
 * Description : Unit tests for EmailServiceImpl verifying HTML email creation,
 *               OTP/welcome/verification templates and error handling without SMTP.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service.impl;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceImplTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailServiceImpl emailService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(emailService, "fromEmail", "noreply@fundoonotes.com");
    }

    @Test
    void shouldSendHtmlEmailSuccessfully() throws Exception {
        MimeMessage mimeMessage = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        emailService.sendEmail("user@example.com", "Test Subject", "<h1>Hello</h1>");

        verify(mailSender).send(mimeMessage);
        assertEquals("Test Subject", mimeMessage.getSubject());
        assertEquals("user@example.com", mimeMessage.getAllRecipients()[0].toString());
    }

    @Test
    void shouldThrowRuntimeExceptionWhenMailSendingFails() {
        MimeMessage mimeMessage = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doThrow(new MailSendException("SMTP unavailable")).when(mailSender).send(mimeMessage);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> emailService.sendEmail("user@example.com", "Test", "<p>Body</p>")
        );

        assertTrue(exception.getMessage().contains("Could not send email"));
    }

    @Test
    void shouldSendOtpEmailWithExpectedSubject() throws Exception {
        MimeMessage mimeMessage = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        emailService.sendOtpEmail("user@example.com", "987654");

        verify(mailSender).send(mimeMessage);
        assertEquals("Fundoo Notes - Password Reset OTP", mimeMessage.getSubject());
        assertEquals("user@example.com", mimeMessage.getAllRecipients()[0].toString());
    }

    @Test
    void shouldSendWelcomeEmailWithExpectedSubject() throws Exception {
        MimeMessage mimeMessage = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        emailService.sendWelcomeEmail("user@example.com", "Ashish");

        verify(mailSender).send(mimeMessage);
        assertEquals("Welcome to Fundoo Notes!", mimeMessage.getSubject());
        assertEquals("user@example.com", mimeMessage.getAllRecipients()[0].toString());
    }

    @Test
    void shouldSendVerificationEmailWithExpectedSubject() throws Exception {
        MimeMessage mimeMessage = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        emailService.sendVerificationEmail(
                "user@example.com",
                "Ashish",
                "http://localhost:5173/verify-email?token=sample-token"
        );

        verify(mailSender).send(mimeMessage);
        assertEquals("Fundoo Notes - Verify Your Email Address", mimeMessage.getSubject());
        assertEquals("user@example.com", mimeMessage.getAllRecipients()[0].toString());
    }
}
