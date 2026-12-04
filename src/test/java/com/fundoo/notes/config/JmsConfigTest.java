package com.fundoo.notes.config;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : JmsConfigTest
 * Description : Tests JmsConfig instantiation and Spring
 *               JMS configuration annotations.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

class JmsConfigTest {

    @Test
    void shouldInstantiateAndDeclareJmsAnnotations() {
        JmsConfig jmsConfig = new JmsConfig();

        assertNotNull(jmsConfig);
        assertTrue(JmsConfig.class.isAnnotationPresent(Configuration.class));
        assertTrue(JmsConfig.class.isAnnotationPresent(EnableJms.class));
    }
}
