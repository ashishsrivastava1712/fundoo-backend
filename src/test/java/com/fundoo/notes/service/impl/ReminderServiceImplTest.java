/*
 * Class Name  : ReminderServiceImplTest
 * Description : Unit tests for ReminderServiceImpl covering reminder creation,
 *               rescheduling, listing, updates, deletion and event publishing.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service.impl;

import com.fundoo.notes.dto.request.ReminderRequestDto;
import com.fundoo.notes.dto.request.ReminderUpdateRequestDto;
import com.fundoo.notes.dto.response.ReminderResponseDto;
import com.fundoo.notes.entity.Note;
import com.fundoo.notes.entity.Reminder;
import com.fundoo.notes.entity.User;
import com.fundoo.notes.event.ReminderEvent;
import com.fundoo.notes.exception.NoteNotFoundException;
import com.fundoo.notes.exception.ResourceNotFoundException;
import com.fundoo.notes.repository.NoteRepository;
import com.fundoo.notes.repository.ReminderRepository;
import com.fundoo.notes.service.ReminderEventPublisher;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReminderServiceImplTest {

    private static final String TOKEN = "Bearer valid.jwt";

    @Mock
    private ReminderRepository reminderRepository;

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private ReminderEventPublisher eventPublisher;

    @Mock
    private AuthenticatedUserResolver userResolver;

    @InjectMocks
    private ReminderServiceImpl reminderService;

    private User user;
    private Note note;

    @BeforeEach
    void setUp() {
        user = new User("Ashish", "ashish@example.com", "encoded");
        user.setId(1L);

        note = new Note("Project Deadline", "Submit final report", user);
        note.setId(10L);
    }

    @Test
    void shouldCreateNewReminderAndPublishEvent() {
        LocalDateTime time = LocalDateTime.of(2027, 8, 20, 10, 0);
        ReminderRequestDto request = new ReminderRequestDto();
        request.setNoteId(10L);
        request.setReminderTime(time);

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(noteRepository.findById(10L)).thenReturn(Optional.of(note));
        when(reminderRepository.findByNoteId(10L)).thenReturn(Optional.empty());
        when(reminderRepository.save(any(Reminder.class))).thenAnswer(invocation -> {
            Reminder reminder = invocation.getArgument(0);
            reminder.setId(50L);
            return reminder;
        });

        ReminderResponseDto response = reminderService.createReminder(request, TOKEN);

        assertEquals(50L, response.getId());
        assertEquals(10L, response.getNoteId());
        assertEquals("Project Deadline", response.getNoteTitle());
        assertEquals(time, response.getReminderTime());

        ArgumentCaptor<ReminderEvent> eventCaptor = ArgumentCaptor.forClass(ReminderEvent.class);
        verify(eventPublisher).publish(eventCaptor.capture());
        assertEquals(1L, eventCaptor.getValue().userId());
        assertEquals(10L, eventCaptor.getValue().noteId());
        assertEquals("ashish@example.com", eventCaptor.getValue().email());
        assertEquals("Project Deadline", eventCaptor.getValue().title());
        assertEquals(time, eventCaptor.getValue().reminderTime());
    }

    @Test
    void shouldRescheduleExistingReminderForSameNote() {
        LocalDateTime oldTime = LocalDateTime.of(2027, 8, 20, 10, 0);
        LocalDateTime newTime = LocalDateTime.of(2027, 8, 21, 15, 0);
        Reminder existing = new Reminder(oldTime, note, user);
        existing.setId(50L);

        ReminderRequestDto request = new ReminderRequestDto();
        request.setNoteId(10L);
        request.setReminderTime(newTime);

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(noteRepository.findById(10L)).thenReturn(Optional.of(note));
        when(reminderRepository.findByNoteId(10L)).thenReturn(Optional.of(existing));
        when(reminderRepository.save(existing)).thenReturn(existing);

        ReminderResponseDto response = reminderService.createReminder(request, TOKEN);

        assertEquals(50L, response.getId());
        assertEquals(newTime, response.getReminderTime());
        verify(eventPublisher).publish(any(ReminderEvent.class));
    }

    @Test
    void shouldThrowNoteNotFoundWhenNoteDoesNotExist() {
        ReminderRequestDto request = new ReminderRequestDto();
        request.setNoteId(999L);
        request.setReminderTime(LocalDateTime.of(2027, 8, 20, 10, 0));

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(noteRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NoteNotFoundException.class, () -> reminderService.createReminder(request, TOKEN));
        verify(eventPublisher, never()).publish(any());
    }

    @Test
    void shouldThrowNoteNotFoundWhenNoteBelongsToAnotherUser() {
        User otherUser = new User("Other", "other@example.com", "encoded");
        otherUser.setId(2L);
        Note otherNote = new Note("Other Note", "Private", otherUser);
        otherNote.setId(20L);

        ReminderRequestDto request = new ReminderRequestDto();
        request.setNoteId(20L);
        request.setReminderTime(LocalDateTime.of(2027, 8, 20, 10, 0));

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(noteRepository.findById(20L)).thenReturn(Optional.of(otherNote));

        assertThrows(NoteNotFoundException.class, () -> reminderService.createReminder(request, TOKEN));
        verify(reminderRepository, never()).save(any());
        verify(eventPublisher, never()).publish(any());
    }

    @Test
    void shouldGetAllRemindersForAuthenticatedUser() {
        LocalDateTime time = LocalDateTime.of(2027, 9, 1, 8, 0);
        Reminder reminder = new Reminder(time, note, user);
        reminder.setId(50L);

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(reminderRepository.findByUserIdOrderByReminderTimeAsc(1L)).thenReturn(List.of(reminder));

        List<ReminderResponseDto> reminders = reminderService.getAllReminders(TOKEN);

        assertEquals(1, reminders.size());
        assertEquals(50L, reminders.get(0).getId());
        assertEquals("Project Deadline", reminders.get(0).getNoteTitle());
    }

    @Test
    void shouldUpdateReminderAndPublishEvent() {
        LocalDateTime newTime = LocalDateTime.of(2027, 10, 10, 16, 0);
        Reminder existing = new Reminder(LocalDateTime.of(2027, 10, 1, 9, 0), note, user);
        existing.setId(50L);

        ReminderUpdateRequestDto request = new ReminderUpdateRequestDto();
        request.setReminderTime(newTime);

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(reminderRepository.findByIdAndUserId(50L, 1L)).thenReturn(Optional.of(existing));
        when(reminderRepository.save(existing)).thenReturn(existing);

        ReminderResponseDto response = reminderService.updateReminder(50L, request, TOKEN);

        assertEquals(50L, response.getId());
        assertEquals(newTime, response.getReminderTime());
        verify(eventPublisher).publish(any(ReminderEvent.class));
    }

    @Test
    void shouldThrowResourceNotFoundWhenUpdatingMissingReminder() {
        ReminderUpdateRequestDto request = new ReminderUpdateRequestDto();
        request.setReminderTime(LocalDateTime.of(2027, 10, 10, 16, 0));

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(reminderRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> reminderService.updateReminder(99L, request, TOKEN)
        );
        verify(eventPublisher, never()).publish(any());
    }

    @Test
    void shouldDeleteReminderSuccessfully() {
        Reminder existing = new Reminder(LocalDateTime.of(2027, 10, 1, 9, 0), note, user);
        existing.setId(50L);

        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(reminderRepository.findByIdAndUserId(50L, 1L)).thenReturn(Optional.of(existing));

        reminderService.deleteReminder(50L, TOKEN);

        verify(reminderRepository).delete(existing);
    }

    @Test
    void shouldThrowResourceNotFoundWhenDeletingMissingReminder() {
        when(userResolver.resolve(TOKEN)).thenReturn(user);
        when(reminderRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reminderService.deleteReminder(99L, TOKEN));
        verify(reminderRepository, never()).delete(any());
    }
}
