package com.fundoo.notes.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : InvalidCredentialsExceptionTest
 * Description : Tests InvalidCredentialsException construction,
 *               inheritance, and error message retention.
 * Author      : Ashish Srivastava
 * Date        : 14/11/2026
 */

class InvalidCredentialsExceptionTest {

    @Test
    void shouldPreserveMessageAndExtendRuntimeException() {
        InvalidCredentialsException exception =
                new InvalidCredentialsException("Invalid email or password");

        assertInstanceOf(RuntimeException.class, exception);
        assertEquals("Invalid email or password", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void shouldBeThrowableWithMessage() {
        InvalidCredentialsException thrown = assertThrows(
                InvalidCredentialsException.class,
                () -> {
                    throw new InvalidCredentialsException("Authentication failed");
                }
        );

        assertEquals("Authentication failed", thrown.getMessage());
    }

    @Test
    void shouldAllowNullMessage() {
        InvalidCredentialsException exception = new InvalidCredentialsException(null);

        assertNull(exception.getMessage());
    }
}
