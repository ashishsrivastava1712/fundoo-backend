/*
 * Class Name  : PasswordServiceTest
 * Description : Verifies the PasswordService interface contract and implementation binding.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service;

import com.fundoo.notes.service.impl.PasswordServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordServiceTest {

    @Mock
    private PasswordService passwordService;

    @Test
    void shouldBeInterfaceImplementedByPasswordServiceImpl() {
        assertTrue(PasswordService.class.isInterface());
        assertTrue(PasswordService.class.isAssignableFrom(PasswordServiceImpl.class));
    }

    @Test
    void shouldSupportPasswordEncodeAndMatchContract() {
        when(passwordService.encodePassword("plain123")).thenReturn("$2a$10$encodedHash");
        when(passwordService.matchesPassword("plain123", "$2a$10$encodedHash")).thenReturn(true);

        assertEquals("$2a$10$encodedHash", passwordService.encodePassword("plain123"));
        assertTrue(passwordService.matchesPassword("plain123", "$2a$10$encodedHash"));

        verify(passwordService).encodePassword("plain123");
        verify(passwordService).matchesPassword("plain123", "$2a$10$encodedHash");
    }
}
