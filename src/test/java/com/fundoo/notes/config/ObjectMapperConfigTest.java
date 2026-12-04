package com.fundoo.notes.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : ObjectMapperConfigTest
 * Description : Tests ObjectMapperConfig bean creation and
 *               basic JSON serialization/deserialization.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

class ObjectMapperConfigTest {

    private final ObjectMapperConfig config = new ObjectMapperConfig();

    @Test
    void shouldCreateFunctionalObjectMapperBean() throws Exception {
        ObjectMapper objectMapper = config.objectMapper();

        assertNotNull(objectMapper);
        assertTrue(ObjectMapperConfig.class.isAnnotationPresent(Configuration.class));

        String json = objectMapper.writeValueAsString(Map.of("title", "Fundoo Notes"));
        assertTrue(json.contains("\"title\":\"Fundoo Notes\""));

        Map<?, ?> parsed = objectMapper.readValue(json, Map.class);
        assertEquals("Fundoo Notes", parsed.get("title"));
    }
}
