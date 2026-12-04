/*
 * Class Name  : RedisServiceImplTest
 * Description : Unit tests for RedisServiceImpl covering save, get, delete,
 *               existence checks and TTL expiration without a live Redis server.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedisServiceImplTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @InjectMocks
    private RedisServiceImpl redisService;

    @Test
    void shouldSaveKeyValueWithDuration() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        Duration ttl = Duration.ofMinutes(5);

        redisService.save("OTP:ashish@example.com", "123456", ttl);

        verify(valueOperations).set("OTP:ashish@example.com", "123456", ttl);
    }

    @Test
    void shouldGetStoredValueByKey() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("OTP:ashish@example.com")).thenReturn("123456");

        Object value = redisService.get("OTP:ashish@example.com");

        assertEquals("123456", value);
    }

    @Test
    void shouldDeleteKey() {
        redisService.delete("BLACKLIST:token");

        verify(redisTemplate).delete("BLACKLIST:token");
    }

    @Test
    void shouldReturnTrueWhenKeyExists() {
        when(redisTemplate.hasKey("BLACKLIST:token")).thenReturn(true);

        assertTrue(redisService.exists("BLACKLIST:token"));
    }

    @Test
    void shouldReturnFalseWhenKeyDoesNotExistOrHasKeyReturnsNull() {
        when(redisTemplate.hasKey("missing")).thenReturn(false);
        when(redisTemplate.hasKey("nullResult")).thenReturn(null);

        assertFalse(redisService.exists("missing"));
        assertFalse(redisService.exists("nullResult"));
    }

    @Test
    void shouldSetKeyExpiry() {
        redisService.setExpiry("session:1", 30L, TimeUnit.MINUTES);

        verify(redisTemplate).expire("session:1", 30L, TimeUnit.MINUTES);
    }
}
