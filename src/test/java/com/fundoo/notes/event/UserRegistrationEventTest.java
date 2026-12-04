package com.fundoo.notes.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : UserRegistrationEventTest
 * Description : Tests UserRegistrationEvent record accessors,
 *               equality, hashCode, and string representation.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

class UserRegistrationEventTest {

    @Test
    void shouldStoreAndExposeAllRegistrationEventFields() {
        UserRegistrationEvent event = new UserRegistrationEvent(
                42L,
                "Ashish",
                "ashish@example.com"
        );

        assertEquals(42L, event.userId());
        assertEquals("Ashish", event.firstName());
        assertEquals("ashish@example.com", event.email());
    }

    @Test
    void shouldSupportRecordEqualityAndHashCode() {
        UserRegistrationEvent first = new UserRegistrationEvent(42L, "Ashish", "ashish@example.com");
        UserRegistrationEvent second = new UserRegistrationEvent(42L, "Ashish", "ashish@example.com");
        UserRegistrationEvent different = new UserRegistrationEvent(43L, "Rahul", "rahul@example.com");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, different);
        assertTrue(first.toString().contains("Ashish"));
        assertTrue(first.toString().contains("ashish@example.com"));
    }

    @Test
    void shouldAllowNullFieldsInRecord() {
        UserRegistrationEvent event = new UserRegistrationEvent(null, null, null);

        assertNull(event.userId());
        assertNull(event.firstName());
        assertNull(event.email());
    }
}
