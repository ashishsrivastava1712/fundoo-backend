package com.fundoo.notes.controller;

import com.fundoo.notes.dto.request.ReminderRequestDto;
import com.fundoo.notes.dto.request.ReminderUpdateRequestDto;
import com.fundoo.notes.dto.response.ReminderResponseDto;
import com.fundoo.notes.service.ReminderService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
 * Class Name  : ReminderControllerTest
 * Description : Tests REST controller endpoints for reminder
 *               creation, listing, updating, and deletion.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

@ExtendWith(MockitoExtension.class)
class ReminderControllerTest {

    private static final String TOKEN = "Bearer sample.jwt.token";

    @Mock
    private ReminderService reminderService;

    @InjectMocks
    private ReminderController reminderController;

    @Test
    void shouldReturnCreatedWhenReminderIsScheduled() {
        LocalDateTime time = LocalDateTime.now().plusDays(1);
        ReminderRequestDto request = new ReminderRequestDto();
        request.setNoteId(10L);
        request.setReminderTime(time);

        ReminderResponseDto response = new ReminderResponseDto(1L, 10L, "Sprint Demo", time);
        when(reminderService.createReminder(request, TOKEN)).thenReturn(response);

        ResponseEntity<ReminderResponseDto> result =
                reminderController.createReminder(request, TOKEN);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertSame(response, result.getBody());
        verify(reminderService).createReminder(request, TOKEN);
    }

    @Test
    void shouldReturnOkWhenFetchingAllReminders() {
        LocalDateTime time = LocalDateTime.now().plusDays(2);
        List<ReminderResponseDto> reminders = List.of(
                new ReminderResponseDto(1L, 10L, "Standup", time)
        );
        when(reminderService.getAllReminders(TOKEN)).thenReturn(reminders);

        ResponseEntity<List<ReminderResponseDto>> result =
                reminderController.getAllReminders(TOKEN);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(1, result.getBody().size());
        verify(reminderService).getAllReminders(TOKEN);
    }

    @Test
    void shouldReturnOkWhenUpdatingReminder() {
        LocalDateTime newTime = LocalDateTime.now().plusDays(3);
        ReminderUpdateRequestDto request = new ReminderUpdateRequestDto();
        request.setReminderTime(newTime);

        ReminderResponseDto response = new ReminderResponseDto(1L, 10L, "Standup", newTime);
        when(reminderService.updateReminder(1L, request, TOKEN)).thenReturn(response);

        ResponseEntity<ReminderResponseDto> result =
                reminderController.updateReminder(1L, request, TOKEN);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertSame(response, result.getBody());
        verify(reminderService).updateReminder(1L, request, TOKEN);
    }

    @Test
    void shouldReturnOkMessageWhenDeletingReminder() {
        ResponseEntity<Map<String, String>> result =
                reminderController.deleteReminder(1L, TOKEN);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("Reminder deleted successfully", result.getBody().get("message"));
        verify(reminderService).deleteReminder(1L, TOKEN);
    }
}
