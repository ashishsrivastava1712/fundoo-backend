package com.fundoo.notes.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : ReminderTest
 * Description : Tests Reminder entity constructors, getters, and setters.
 * Author      : Ashish Srivastava
 * Date        : 27/11/2026
 */

class ReminderTest {

    @Test
    void shouldCreateReminderUsingParameterizedConstructor() {
        User user = new User("Ashish", "ashish@example.com", "encoded");
        user.setId(1L);
        Note note = new Note("Release", "Deploy v2", user);
        note.setId(10L);
        LocalDateTime reminderTime = LocalDateTime.of(2026, 12, 15, 10, 0);

        Reminder reminder = new Reminder(reminderTime, note, user);

        assertNull(reminder.getId());
        assertEquals(reminderTime, reminder.getReminderTime());
        assertSame(note, reminder.getNote());
        assertSame(user, reminder.getUser());
    }

    @Test
    void shouldSetAndGetAllReminderFields() {
        User user = new User("Ashish", "ashish@example.com", "encoded");
        Note note = new Note("Retro", "Team feedback", user);
        LocalDateTime reminderTime = LocalDateTime.of(2026, 12, 20, 14, 30);

        Reminder reminder = new Reminder();
        reminder.setId(99L);
        reminder.setReminderTime(reminderTime);
        reminder.setNote(note);
        reminder.setUser(user);

        assertEquals(99L, reminder.getId());
        assertEquals(reminderTime, reminder.getReminderTime());
        assertSame(note, reminder.getNote());
        assertSame(user, reminder.getUser());
    }

    @Test
    void shouldCreateEmptyReminderWithDefaultConstructor() {
        Reminder reminder = new Reminder();

        assertNull(reminder.getId());
        assertNull(reminder.getReminderTime());
        assertNull(reminder.getNote());
        assertNull(reminder.getUser());
    }
}
