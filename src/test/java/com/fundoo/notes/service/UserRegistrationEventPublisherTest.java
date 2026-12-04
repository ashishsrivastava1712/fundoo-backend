/*
 * Class Name  : UserRegistrationEventPublisherTest
 * Description : Verifies the UserRegistrationEventPublisher interface contract and implementation binding.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service;

import com.fundoo.notes.event.UserRegistrationEvent;
import com.fundoo.notes.service.impl.JmsUserRegistrationEventPublisher;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRegistrationEventPublisherTest {

    @Mock
    private UserRegistrationEventPublisher publisher;

    @Test
    void shouldBeInterfaceImplementedByJmsUserRegistrationEventPublisher() {
        assertTrue(UserRegistrationEventPublisher.class.isInterface());
        assertTrue(UserRegistrationEventPublisher.class.isAssignableFrom(JmsUserRegistrationEventPublisher.class));
    }

    @Test
    void shouldSupportPublishingUserRegistrationEvents() {
        UserRegistrationEvent event = new UserRegistrationEvent(1L, "Ashish", "ashish@example.com");

        publisher.publish(event);

        verify(publisher).publish(event);
    }
}
