package com.fundoo.notes.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : RabbitMQConfigTest
 * Description : Tests RabbitMQ queue, exchange, binding, converter,
 *               template, and listener container factory beans.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

@ExtendWith(MockitoExtension.class)
class RabbitMQConfigTest {

    private RabbitMQConfig config;

    @Mock
    private ConnectionFactory connectionFactory;

    @BeforeEach
    void setUp() {
        config = new RabbitMQConfig();
        ReflectionTestUtils.setField(config, "reminderQueue", "reminder.queue");
        ReflectionTestUtils.setField(config, "reminderExchange", "reminder.exchange");
        ReflectionTestUtils.setField(config, "reminderRoutingKey", "reminder.routing.key");
    }

    @Test
    void shouldDeclareConfigurationAndEnableRabbitAnnotations() {
        assertTrue(RabbitMQConfig.class.isAnnotationPresent(Configuration.class));
        assertTrue(RabbitMQConfig.class.isAnnotationPresent(EnableRabbit.class));
    }

    @Test
    void shouldCreateDurableReminderQueueExchangeAndBinding() {
        Queue queue = config.reminderQueue();
        DirectExchange exchange = config.reminderExchange();
        Binding binding = config.reminderBinding();

        assertEquals("reminder.queue", queue.getName());
        assertTrue(queue.isDurable());

        assertEquals("reminder.exchange", exchange.getName());

        assertEquals("reminder.queue", binding.getDestination());
        assertEquals("reminder.exchange", binding.getExchange());
        assertEquals("reminder.routing.key", binding.getRoutingKey());
    }

    @Test
    void shouldCreateJsonMessageConverterTemplateAndListenerFactory() {
        MessageConverter converter = config.jacksonJsonMessageConverter();
        assertInstanceOf(JacksonJsonMessageConverter.class, converter);

        RabbitTemplate template = config.rabbitTemplate(connectionFactory, converter);
        assertSame(connectionFactory, template.getConnectionFactory());
        assertSame(converter, template.getMessageConverter());

        SimpleRabbitListenerContainerFactory factory =
                config.rabbitListenerContainerFactory(connectionFactory, converter);
        assertNotNull(factory);
        assertSame(connectionFactory, ReflectionTestUtils.getField(factory, "connectionFactory"));
        assertSame(converter, ReflectionTestUtils.getField(factory, "messageConverter"));
    }
}
