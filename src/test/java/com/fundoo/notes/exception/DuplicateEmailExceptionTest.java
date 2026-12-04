package com.fundoo.notes.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : DuplicateEmailExceptionTest
 * Description : Tests DuplicateEmailException construction,
 *               inheritance, and error message retention.
 * Author      : Ashish Srivastava
 * Date        : 14/11/2026
 */

class DuplicateEmailExceptionTest {

    @Test
    void shouldPreserveMessageAndExtendRuntimeException() {
        DuplicateEmailException exception =
                new DuplicateEmailException("Email already registered");

        assertInstanceOf(RuntimeException.class, exception);
        assertEquals("Email already registered", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void shouldBeThrowableWithMessage() {
        DuplicateEmailException thrown = assertThrows(
                DuplicateEmailException.class,
                () -> {
                    throw new DuplicateEmailException("Duplicate email: user@example.com");
                }
        );

        assertEquals("Duplicate email: user@example.com", thrown.getMessage());
    }

    @Test
    void shouldAllowNullMessage() {
        DuplicateEmailException exception = new DuplicateEmailException(null);

        assertNull(exception.getMessage());
    }
}
