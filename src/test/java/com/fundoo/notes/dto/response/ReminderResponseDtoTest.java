package com.fundoo.notes.dto.response;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : ReminderResponseDtoTest
 * Description : Tests ReminderResponseDto constructors, getters, and setters.
 * Author      : Ashish Srivastava
 * Date        : 27/11/2026
 */

class ReminderResponseDtoTest {

    @Test
    void shouldInitializeViaParameterizedConstructor() {
        LocalDateTime time = LocalDateTime.of(2026, 12, 10, 8, 45);
        ReminderResponseDto dto = new ReminderResponseDto(1L, 10L, "Daily Standup", time);

        assertEquals(1L, dto.getId());
        assertEquals(10L, dto.getNoteId());
        assertEquals("Daily Standup", dto.getNoteTitle());
        assertEquals(time, dto.getReminderTime());
    }

    @Test
    void shouldSupportDefaultConstructorAndSetters() {
        ReminderResponseDto dto = new ReminderResponseDto();

        assertNull(dto.getId());
        assertNull(dto.getNoteId());
        assertNull(dto.getNoteTitle());
        assertNull(dto.getReminderTime());

        LocalDateTime time = LocalDateTime.of(2026, 12, 11, 16, 15);
        dto.setId(5L);
        dto.setNoteId(20L);
        dto.setNoteTitle("Demo");
        dto.setReminderTime(time);

        assertEquals(5L, dto.getId());
        assertEquals(20L, dto.getNoteId());
        assertEquals("Demo", dto.getNoteTitle());
        assertEquals(time, dto.getReminderTime());
    }
}
