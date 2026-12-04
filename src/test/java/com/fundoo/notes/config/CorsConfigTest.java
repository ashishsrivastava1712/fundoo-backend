package com.fundoo.notes.config;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : CorsConfigTest
 * Description : Tests CorsConfig mappings, allowed origins,
 *               HTTP methods, headers, and credentials policy.
 * Author      : Ashish Srivastava
 * Date        : 27/11/2026
 */

class CorsConfigTest {

    private static class TestableCorsRegistry extends CorsRegistry {
        Map<String, CorsConfiguration> getRegisteredConfigurations() {
            return super.getCorsConfigurations();
        }
    }

    @Test
    void shouldRegisterExpectedCorsMappings() {
        CorsConfig corsConfig = new CorsConfig();
        TestableCorsRegistry registry = new TestableCorsRegistry();

        corsConfig.addCorsMappings(registry);

        Map<String, CorsConfiguration> configurations = registry.getRegisteredConfigurations();
        CorsConfiguration config = configurations.get("/**");

        assertNotNull(config);
        assertEquals(
                List.of("http://localhost:5173", "http://localhost:3000"),
                config.getAllowedOrigins()
        );
        assertEquals(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"),
                config.getAllowedMethods()
        );
        assertEquals(List.of("*"), config.getAllowedHeaders());
        assertEquals(Boolean.TRUE, config.getAllowCredentials());
    }

    @Test
    void shouldImplementWebMvcConfigurerAndDeclareConfiguration() {
        CorsConfig corsConfig = new CorsConfig();

        assertInstanceOf(WebMvcConfigurer.class, corsConfig);
        assertTrue(CorsConfig.class.isAnnotationPresent(Configuration.class));
    }
}
