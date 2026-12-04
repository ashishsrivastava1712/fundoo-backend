package com.fundoo.notes.config;

import org.junit.jupiter.api.Test;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : CacheConfigTest
 * Description : Tests CacheConfig instantiation and Spring
 *               caching configuration annotations.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

class CacheConfigTest {

    @Test
    void shouldInstantiateAndDeclareCachingAnnotations() {
        CacheConfig cacheConfig = new CacheConfig();

        assertNotNull(cacheConfig);
        assertTrue(CacheConfig.class.isAnnotationPresent(Configuration.class));
        assertTrue(CacheConfig.class.isAnnotationPresent(EnableCaching.class));
    }
}
