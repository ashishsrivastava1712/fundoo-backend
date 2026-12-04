package com.fundoo.notes.event;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : ReminderEventTest
 * Description : Tests ReminderEvent record accessors, equality,
 *               hashCode, and string representation.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

class ReminderEventTest {

    @Test
    void shouldStoreAndExposeAllReminderEventFields() {
        LocalDateTime reminderTime = LocalDateTime.of(2026, 12, 10, 9, 30);

        ReminderEvent event = new ReminderEvent(
                1L,
                25L,
                "ashish@example.com",
                "Sprint Review",
                reminderTime
        );

        assertEquals(1L, event.userId());
        assertEquals(25L, event.noteId());
        assertEquals("ashish@example.com", event.email());
        assertEquals("Sprint Review", event.title());
        assertEquals(reminderTime, event.reminderTime());
    }

    @Test
    void shouldSupportRecordEqualityAndHashCode() {
        LocalDateTime reminderTime = LocalDateTime.of(2026, 12, 10, 9, 30);

        ReminderEvent first = new ReminderEvent(1L, 25L, "ashish@example.com", "Demo", reminderTime);
        ReminderEvent second = new ReminderEvent(1L, 25L, "ashish@example.com", "Demo", reminderTime);
        ReminderEvent different = new ReminderEvent(2L, 25L, "other@example.com", "Demo", reminderTime);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, different);
        assertTrue(first.toString().contains("ashish@example.com"));
        assertTrue(first.toString().contains("Demo"));
    }

    @Test
    void shouldAllowNullFieldsInRecord() {
        ReminderEvent event = new ReminderEvent(null, null, null, null, null);

        assertNull(event.userId());
        assertNull(event.noteId());
        assertNull(event.email());
        assertNull(event.title());
        assertNull(event.reminderTime());
    }
}
