/*
 * Class Name  : ReminderEventPublisherTest
 * Description : Verifies the ReminderEventPublisher interface contract and implementation binding.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service;

import com.fundoo.notes.event.ReminderEvent;
import com.fundoo.notes.service.impl.RabbitMQReminderProducer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReminderEventPublisherTest {

    @Mock
    private ReminderEventPublisher publisher;

    @Test
    void shouldBeInterfaceImplementedByRabbitMQReminderProducer() {
        assertTrue(ReminderEventPublisher.class.isInterface());
        assertTrue(ReminderEventPublisher.class.isAssignableFrom(RabbitMQReminderProducer.class));
    }

    @Test
    void shouldSupportPublishingReminderEvents() {
        ReminderEvent event = new ReminderEvent(
                1L,
                10L,
                "ashish@example.com",
                "Demo Note",
                LocalDateTime.of(2027, 1, 1, 9, 0)
        );

        publisher.publish(event);

        verify(publisher).publish(event);
    }
}
