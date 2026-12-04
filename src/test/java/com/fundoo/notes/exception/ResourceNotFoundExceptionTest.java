package com.fundoo.notes.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : ResourceNotFoundExceptionTest
 * Description : Tests ResourceNotFoundException construction,
 *               inheritance, and error message retention.
 * Author      : Ashish Srivastava
 * Date        : 27/11/2026
 */

class ResourceNotFoundExceptionTest {

    @Test
    void shouldPreserveMessageAndExtendRuntimeException() {
        ResourceNotFoundException exception =
                new ResourceNotFoundException("Label not found");

        assertInstanceOf(RuntimeException.class, exception);
        assertEquals("Label not found", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void shouldBeThrowableWithMessage() {
        ResourceNotFoundException thrown = assertThrows(
                ResourceNotFoundException.class,
                () -> {
                    throw new ResourceNotFoundException("Reminder not found");
                }
        );

        assertEquals("Reminder not found", thrown.getMessage());
    }

    @Test
    void shouldAllowNullMessage() {
        ResourceNotFoundException exception = new ResourceNotFoundException(null);

        assertNull(exception.getMessage());
    }
}
