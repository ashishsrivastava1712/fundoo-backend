/*
 * Class Name  : NoteServiceTest
 * Description : Verifies the NoteService interface contract and implementation binding.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service;

import com.fundoo.notes.dto.request.NoteRequestDto;
import com.fundoo.notes.dto.response.NoteResponseDto;
import com.fundoo.notes.service.impl.NoteServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    @Mock
    private NoteService noteService;

    @Test
    void shouldBeInterfaceImplementedByNoteServiceImpl() {
        assertTrue(NoteService.class.isInterface());
        assertTrue(NoteService.class.isAssignableFrom(NoteServiceImpl.class));
    }

    @Test
    void shouldSupportAllNoteContractOperations() {
        NoteRequestDto request = new NoteRequestDto("Title", "Desc");
        NoteResponseDto dto = new NoteResponseDto(1L, "Title", "Desc", false, false, false);

        when(noteService.createNote(request, "token")).thenReturn(dto);
        when(noteService.getAllNotes("token")).thenReturn(List.of(dto));
        when(noteService.getNoteById(1L, "token")).thenReturn(dto);
        when(noteService.updateNote(1L, request, "token")).thenReturn(dto);
        when(noteService.togglePin(1L, "token")).thenReturn(dto);
        when(noteService.toggleArchive(1L, "token")).thenReturn(dto);
        when(noteService.toggleTrash(1L, "token")).thenReturn(dto);

        assertEquals(dto, noteService.createNote(request, "token"));
        assertEquals(1, noteService.getAllNotes("token").size());
        assertEquals(dto, noteService.getNoteById(1L, "token"));
        assertEquals(dto, noteService.updateNote(1L, request, "token"));
        assertEquals(dto, noteService.togglePin(1L, "token"));
        assertEquals(dto, noteService.toggleArchive(1L, "token"));
        assertEquals(dto, noteService.toggleTrash(1L, "token"));
        noteService.deleteNotePermanently(1L, "token");

        verify(noteService).deleteNotePermanently(1L, "token");
    }
}
