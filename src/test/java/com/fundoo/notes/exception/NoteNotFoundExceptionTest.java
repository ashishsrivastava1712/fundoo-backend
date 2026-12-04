package com.fundoo.notes.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : NoteNotFoundExceptionTest
 * Description : Tests NoteNotFoundException construction,
 *               inheritance, and error message retention.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

class NoteNotFoundExceptionTest {

    @Test
    void shouldPreserveMessageAndExtendRuntimeException() {
        NoteNotFoundException exception =
                new NoteNotFoundException("Note not found with id: 10");

        assertInstanceOf(RuntimeException.class, exception);
        assertEquals("Note not found with id: 10", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void shouldBeThrowableWithMessage() {
        NoteNotFoundException thrown = assertThrows(
                NoteNotFoundException.class,
                () -> {
                    throw new NoteNotFoundException("Requested note does not exist");
                }
        );

        assertEquals("Requested note does not exist", thrown.getMessage());
    }

    @Test
    void shouldAllowNullMessage() {
        NoteNotFoundException exception = new NoteNotFoundException(null);

        assertNull(exception.getMessage());
    }
}
