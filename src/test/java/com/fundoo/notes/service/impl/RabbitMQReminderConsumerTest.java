/*
 * Class Name  : RabbitMQReminderConsumerTest
 * Description : Unit tests for RabbitMQReminderConsumer verifying listener metadata
 *               and reminder event consumption behavior.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service.impl;

import com.fundoo.notes.event.ReminderEvent;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.annotation.RabbitListener;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class RabbitMQReminderConsumerTest {

    private final RabbitMQReminderConsumer consumer = new RabbitMQReminderConsumer();

    @Test
    void shouldConsumeValidReminderEventWithoutException() {
        ReminderEvent event = new ReminderEvent(
                1L,
                42L,
                "ashish@example.com",
                "Finish Sprint Review",
                LocalDateTime.of(2027, 6, 15, 14, 30)
        );

        assertDoesNotThrow(() -> consumer.consume(event));
    }

    @Test
    void shouldThrowNullPointerExceptionWhenEventIsNull() {
        assertThrows(NullPointerException.class, () -> consumer.consume(null));
    }

    @Test
    void shouldDeclareRabbitListenerAnnotationForReminderQueue() throws NoSuchMethodException {
        Method method = RabbitMQReminderConsumer.class.getMethod("consume", ReminderEvent.class);
        RabbitListener listener = method.getAnnotation(RabbitListener.class);

        assertNotNull(listener);
        assertArrayEquals(new String[]{"${app.rabbitmq.reminder-queue}"}, listener.queues());
    }
}
