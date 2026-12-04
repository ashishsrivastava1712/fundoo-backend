/*
 * Class Name  : JmsUserRegistrationEventPublisherTest
 * Description : Unit tests for JmsUserRegistrationEventPublisher verifying
 *               JSON serialization, JMS queue dispatch and error propagation.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fundoo.notes.event.UserRegistrationEvent;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jms.core.JmsTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JmsUserRegistrationEventPublisherTest {

    private static final String REGISTRATION_QUEUE = "user.registration.queue";

    @Mock
    private JmsTemplate jmsTemplate;

    @Mock
    private ObjectMapper objectMapper;

    private JmsUserRegistrationEventPublisher publisher;

    @BeforeEach
    void setUp() {
        publisher = new JmsUserRegistrationEventPublisher(
                jmsTemplate,
                objectMapper,
                REGISTRATION_QUEUE
        );
    }

    @Test
    void shouldSerializeAndPublishRegistrationEventToQueue() throws Exception {
        UserRegistrationEvent event = new UserRegistrationEvent(1L, "Ashish", "ashish@example.com");
        String payload = "{\"userId\":1,\"firstName\":\"Ashish\",\"email\":\"ashish@example.com\"}";

        when(objectMapper.writeValueAsString(event)).thenReturn(payload);

        publisher.publish(event);

        verify(objectMapper).writeValueAsString(event);
        verify(jmsTemplate).convertAndSend(REGISTRATION_QUEUE, payload);
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenSerializationFails() throws Exception {
        UserRegistrationEvent event = new UserRegistrationEvent(1L, "Ashish", "ashish@example.com");

        when(objectMapper.writeValueAsString(event))
                .thenThrow(new JsonProcessingException("Serialization failure") {});

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> publisher.publish(event)
        );

        assertEquals("Unable to serialize user registration event", exception.getMessage());
        verify(jmsTemplate, never()).convertAndSend(anyString(), any(Object.class));
    }
}
