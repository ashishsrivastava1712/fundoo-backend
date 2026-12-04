package com.fundoo.notes.dto.response;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : NoteResponseDtoTest
 * Description : Tests NoteResponseDto constructors, default values,
 *               getters, and setters.
 * Author      : Ashish Srivastava
 * Date        : 14/11/2026
 */

class NoteResponseDtoTest {

    @Test
    void shouldInitializeViaParameterizedConstructor() {
        NoteResponseDto dto = new NoteResponseDto(
                10L,
                "Sprint Plan",
                "Finish backend tests",
                true,
                false,
                false
        );

        assertEquals(10L, dto.getId());
        assertEquals("Sprint Plan", dto.getTitle());
        assertEquals("Finish backend tests", dto.getDescription());
        assertTrue(dto.isPinned());
        assertFalse(dto.isArchived());
        assertFalse(dto.isTrashed());
        assertNull(dto.getColor());
        assertNotNull(dto.getLabels());
        assertTrue(dto.getLabels().isEmpty());
        assertNull(dto.getReminderTime());
    }

    @Test
    void shouldSupportDefaultConstructorAndAllSetters() {
        NoteResponseDto dto = new NoteResponseDto();

        assertNull(dto.getId());
        assertNull(dto.getTitle());
        assertNull(dto.getDescription());
        assertNull(dto.getColor());
        assertFalse(dto.isPinned());
        assertFalse(dto.isArchived());
        assertFalse(dto.isTrashed());
        assertNotNull(dto.getLabels());
        assertTrue(dto.getLabels().isEmpty());
        assertNull(dto.getReminderTime());

        LocalDateTime reminderTime = LocalDateTime.of(2026, 12, 12, 10, 0);
        List<LabelResponseDto> labels = List.of(new LabelResponseDto(1L, "Work"));

        dto.setId(25L);
        dto.setTitle("Updated Note");
        dto.setDescription("Updated details");
        dto.setColor("#CCFF90");
        dto.setPinned(true);
        dto.setArchived(true);
        dto.setTrashed(true);
        dto.setLabels(labels);
        dto.setReminderTime(reminderTime);

        assertEquals(25L, dto.getId());
        assertEquals("Updated Note", dto.getTitle());
        assertEquals("Updated details", dto.getDescription());
        assertEquals("#CCFF90", dto.getColor());
        assertTrue(dto.isPinned());
        assertTrue(dto.isArchived());
        assertTrue(dto.isTrashed());
        assertEquals(labels, dto.getLabels());
        assertEquals(reminderTime, dto.getReminderTime());
    }
}
