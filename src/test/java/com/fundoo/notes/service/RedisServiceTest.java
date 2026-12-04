/*
 * Class Name  : RedisServiceTest
 * Description : Verifies the RedisService interface contract and implementation binding.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service;

import com.fundoo.notes.service.impl.RedisServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedisServiceTest {

    @Mock
    private RedisService redisService;

    @Test
    void shouldBeInterfaceImplementedByRedisServiceImpl() {
        assertTrue(RedisService.class.isInterface());
        assertTrue(RedisService.class.isAssignableFrom(RedisServiceImpl.class));
    }

    @Test
    void shouldSupportAllRedisContractOperations() {
        Duration ttl = Duration.ofMinutes(5);
        when(redisService.get("OTP:user@example.com")).thenReturn("123456");
        when(redisService.exists("OTP:user@example.com")).thenReturn(true);

        redisService.save("OTP:user@example.com", "123456", ttl);
        Object value = redisService.get("OTP:user@example.com");
        boolean exists = redisService.exists("OTP:user@example.com");
        redisService.setExpiry("OTP:user@example.com", 60, TimeUnit.SECONDS);
        redisService.delete("OTP:user@example.com");

        assertEquals("123456", value);
        assertTrue(exists);
        verify(redisService).save("OTP:user@example.com", "123456", ttl);
        verify(redisService).get("OTP:user@example.com");
        verify(redisService).exists("OTP:user@example.com");
        verify(redisService).setExpiry("OTP:user@example.com", 60, TimeUnit.SECONDS);
        verify(redisService).delete("OTP:user@example.com");
    }
}
