/*
 * Class Name  : UserRegistrationEventConsumerTest
 * Description : Unit tests for UserRegistrationEventConsumer verifying JMS message
 *               deserialization, verification link generation, email dispatch and error handling.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fundoo.notes.event.UserRegistrationEvent;
import com.fundoo.notes.service.EmailService;
import com.fundoo.notes.service.TokenService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRegistrationEventConsumerTest {

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private EmailService emailService;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private UserRegistrationEventConsumer consumer;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(consumer, "frontendUrl", "http://localhost:5173");
    }

    @Test
    void shouldConsumeRegistrationEventAndSendVerificationEmail() throws Exception {
        String message = "{\"userId\":1,\"firstName\":\"Ashish\",\"email\":\"ashish@example.com\"}";
        UserRegistrationEvent event = new UserRegistrationEvent(1L, "Ashish", "ashish@example.com");

        when(objectMapper.readValue(message, UserRegistrationEvent.class)).thenReturn(event);
        when(tokenService.generateToken("ashish@example.com")).thenReturn("verify.jwt.token");

        consumer.consume(message);

        verify(tokenService).generateToken("ashish@example.com");
        verify(emailService).sendVerificationEmail(
                "ashish@example.com",
                "Ashish",
                "http://localhost:5173/verify-email?token=verify.jwt.token"
        );
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenDeserializationFails() throws Exception {
        String invalidJson = "{invalid-json}";

        when(objectMapper.readValue(invalidJson, UserRegistrationEvent.class))
                .thenThrow(new JsonProcessingException("Malformed JSON") {});

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> consumer.consume(invalidJson)
        );

        assertEquals("Unable to process registration event", exception.getMessage());
        verify(emailService, never()).sendVerificationEmail(anyString(), anyString(), anyString());
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenVerificationEmailDispatchFails() throws Exception {
        String message = "{\"userId\":1,\"firstName\":\"Ashish\",\"email\":\"ashish@example.com\"}";
        UserRegistrationEvent event = new UserRegistrationEvent(1L, "Ashish", "ashish@example.com");

        when(objectMapper.readValue(message, UserRegistrationEvent.class)).thenReturn(event);
        when(tokenService.generateToken("ashish@example.com")).thenReturn("verify.jwt.token");
        doThrow(new RuntimeException("SMTP failure"))
                .when(emailService)
                .sendVerificationEmail(anyString(), anyString(), anyString());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> consumer.consume(message)
        );

        assertEquals("Unable to process registration event", exception.getMessage());
    }
}
