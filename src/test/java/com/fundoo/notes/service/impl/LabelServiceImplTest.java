/*
 * Class Name  : LabelServiceImplTest
 * Description : Unit tests for LabelServiceImpl covering label CRUD,
 *               duplicate validation, note detachment and note-label assignment.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service.impl;

import com.fundoo.notes.dto.request.LabelRequestDto;
import com.fundoo.notes.dto.response.LabelResponseDto;
import com.fundoo.notes.entity.Label;
import com.fundoo.notes.entity.Note;
import com.fundoo.notes.entity.User;
import com.fundoo.notes.exception.DuplicateEmailException;
import com.fundoo.notes.exception.NoteNotFoundException;
import com.fundoo.notes.exception.ResourceNotFoundException;
import com.fundoo.notes.repository.LabelRepository;
import com.fundoo.notes.repository.NoteRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LabelServiceImplTest {

    private static final String TOKEN = "Bearer valid.jwt";

    @Mock
    private LabelRepository labelRepository;

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private AuthenticatedUserResolver userResolver;

    @InjectMocks
    private LabelServiceImpl labelService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("Ashish", "ashish@example.com", "encoded");
        user.setId(1L);
    }

    @Test
    void shouldCreateLabelAndTrimNameSuccessfully() {
        LabelRequestDto request = new LabelRequestDto();
        request.setName("  Work  ");

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(labelRepository.existsByUserIdAndNameIgnoreCase(1L, "Work")).thenReturn(false);
        when(labelRepository.save(any(Label.class))).thenAnswer(invocation -> {
            Label label = invocation.getArgument(0);
            label.setId(10L);
            return label;
        });

        LabelResponseDto response = labelService.createLabel(request, TOKEN);

        assertEquals(10L, response.getId());
        assertEquals("Work", response.getName());
    }

    @Test
    void shouldRejectDuplicateLabelCreation() {
        LabelRequestDto request = new LabelRequestDto();
        request.setName("Work");

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(labelRepository.existsByUserIdAndNameIgnoreCase(1L, "Work")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> labelService.createLabel(request, TOKEN));
        verify(labelRepository, never()).save(any(Label.class));
    }

    @Test
    void shouldGetAllLabelsForUser() {
        Label l1 = new Label("Archive", user);
        l1.setId(1L);
        Label l2 = new Label("Work", user);
        l2.setId(2L);

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(labelRepository.findByUserIdOrderByNameAsc(1L)).thenReturn(List.of(l1, l2));

        List<LabelResponseDto> result = labelService.getAllLabels(TOKEN);

        assertEquals(2, result.size());
        assertEquals("Archive", result.get(0).getName());
        assertEquals("Work", result.get(1).getName());
    }

    @Test
    void shouldUpdateLabelNameSuccessfully() {
        Label existing = new Label("Work", user);
        existing.setId(10L);

        LabelRequestDto request = new LabelRequestDto();
        request.setName("Projects");

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(labelRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(existing));
        when(labelRepository.existsByUserIdAndNameIgnoreCase(1L, "Projects")).thenReturn(false);
        when(labelRepository.save(existing)).thenReturn(existing);

        LabelResponseDto response = labelService.updateLabel(10L, request, TOKEN);

        assertEquals(10L, response.getId());
        assertEquals("Projects", response.getName());
    }

    @Test
    void shouldAllowRenamingLabelWithDifferentCaseOfSameName() {
        Label existing = new Label("work", user);
        existing.setId(10L);

        LabelRequestDto request = new LabelRequestDto();
        request.setName("WORK");

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(labelRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(existing));
        when(labelRepository.save(existing)).thenReturn(existing);

        LabelResponseDto response = labelService.updateLabel(10L, request, TOKEN);

        assertEquals("WORK", response.getName());
        verify(labelRepository, never()).existsByUserIdAndNameIgnoreCase(anyLong(), anyString());
    }

    @Test
    void shouldRejectUpdateWhenTargetNameAlreadyExists() {
        Label existing = new Label("Work", user);
        existing.setId(10L);

        LabelRequestDto request = new LabelRequestDto();
        request.setName("Personal");

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(labelRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(existing));
        when(labelRepository.existsByUserIdAndNameIgnoreCase(1L, "Personal")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> labelService.updateLabel(10L, request, TOKEN));
        verify(labelRepository, never()).save(any(Label.class));
    }

    @Test
    void shouldDeleteLabelAndDetachFromUsersNotes() {
        Label label = new Label("Work", user);
        label.setId(10L);
        Label otherLabel = new Label("Home", user);
        otherLabel.setId(11L);

        Note note = new Note("Note 1", "Desc", user);
        note.setId(100L);
        note.getLabels().add(label);
        note.getLabels().add(otherLabel);

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(labelRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(label));
        when(noteRepository.findByUserId(1L)).thenReturn(List.of(note));

        labelService.deleteLabel(10L, TOKEN);

        assertEquals(1, note.getLabels().size());
        assertTrue(note.getLabels().contains(otherLabel));
        verify(labelRepository).delete(label);
    }

    @Test
    void shouldThrowResourceNotFoundWhenDeletingMissingLabel() {
        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(labelRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> labelService.deleteLabel(99L, TOKEN));
        verify(labelRepository, never()).delete(any(Label.class));
    }

    @Test
    void shouldAssignLabelToNoteSuccessfully() {
        Label label = new Label("Work", user);
        label.setId(10L);
        Note note = new Note("Title", "Desc", user);
        note.setId(100L);

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(labelRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(label));
        when(noteRepository.findById(100L)).thenReturn(Optional.of(note));

        labelService.assignLabelToNote(10L, 100L, TOKEN);

        assertTrue(note.getLabels().contains(label));
        verify(noteRepository).save(note);
    }

    @Test
    void shouldRejectAssigningLabelToAnotherUsersNote() {
        User otherUser = new User("Other", "other@example.com", "encoded");
        otherUser.setId(2L);

        Label label = new Label("Work", user);
        label.setId(10L);
        Note otherNote = new Note("Private", "Desc", otherUser);
        otherNote.setId(100L);

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(labelRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(label));
        when(noteRepository.findById(100L)).thenReturn(Optional.of(otherNote));

        assertThrows(NoteNotFoundException.class, () -> labelService.assignLabelToNote(10L, 100L, TOKEN));
        verify(noteRepository, never()).save(any(Note.class));
    }

    @Test
    void shouldRemoveLabelFromNoteSuccessfully() {
        Label label = new Label("Work", user);
        label.setId(10L);
        Note note = new Note("Title", "Desc", user);
        note.setId(100L);
        note.getLabels().add(label);

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(labelRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(label));
        when(noteRepository.findById(100L)).thenReturn(Optional.of(note));

        labelService.removeLabelFromNote(10L, 100L, TOKEN);

        assertTrue(note.getLabels().isEmpty());
        verify(noteRepository).save(note);
    }

    @Test
    void shouldThrowNoteNotFoundWhenRemovingLabelFromMissingNote() {
        Label label = new Label("Work", user);
        label.setId(10L);

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(labelRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(label));
        when(noteRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(NoteNotFoundException.class, () -> labelService.removeLabelFromNote(10L, 404L, TOKEN));
    }
}
