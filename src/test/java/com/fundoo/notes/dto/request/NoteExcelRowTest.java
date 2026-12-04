package com.fundoo.notes.dto.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : NoteExcelRowTest
 * Description : Tests NoteExcelRow record accessors, equality,
 *               hashCode, and string representation.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

class NoteExcelRowTest {

    @Test
    void shouldExposeTitleAndDescription() {
        NoteExcelRow row = new NoteExcelRow("Architecture", "Layered design");

        assertEquals("Architecture", row.title());
        assertEquals("Layered design", row.description());
    }

    @Test
    void shouldSupportRecordEqualityAndHashCode() {
        NoteExcelRow first = new NoteExcelRow("Title", "Description");
        NoteExcelRow second = new NoteExcelRow("Title", "Description");
        NoteExcelRow different = new NoteExcelRow("Other", "Description");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, different);
        assertTrue(first.toString().contains("Title"));
        assertTrue(first.toString().contains("Description"));
    }

    @Test
    void shouldAllowNullValues() {
        NoteExcelRow row = new NoteExcelRow(null, null);

        assertNull(row.title());
        assertNull(row.description());
    }
}
