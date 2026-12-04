/*
 * Class Name  : RabbitMQReminderProducerTest
 * Description : Unit tests for RabbitMQReminderProducer verifying RabbitTemplate dispatch
 *               with configured exchange and routing key.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service.impl;

import com.fundoo.notes.event.ReminderEvent;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RabbitMQReminderProducerTest {

    private static final String EXCHANGE = "reminder.exchange";
    private static final String ROUTING_KEY = "reminder.routing.key";

    @Mock
    private RabbitTemplate rabbitTemplate;

    private RabbitMQReminderProducer producer;

    @BeforeEach
    void setUp() {
        producer = new RabbitMQReminderProducer(rabbitTemplate, EXCHANGE, ROUTING_KEY);
    }

    @Test
    void shouldPublishReminderEventToExchangeAndRoutingKey() {
        ReminderEvent event = new ReminderEvent(
                1L,
                10L,
                "ashish@example.com",
                "Weekly Sync",
                LocalDateTime.of(2027, 7, 1, 9, 0)
        );

        producer.publish(event);

        verify(rabbitTemplate).convertAndSend(EXCHANGE, ROUTING_KEY, event);
    }

    @Test
    void shouldPropagateAmqpExceptionWhenBrokerFails() {
        ReminderEvent event = new ReminderEvent(
                1L,
                10L,
                "ashish@example.com",
                "Weekly Sync",
                LocalDateTime.of(2027, 7, 1, 9, 0)
        );

        doThrow(new AmqpException("Broker unreachable"))
                .when(rabbitTemplate).convertAndSend(EXCHANGE, ROUTING_KEY, event);

        assertThrows(AmqpException.class, () -> producer.publish(event));
    }
}
