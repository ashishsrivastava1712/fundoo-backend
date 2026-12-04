/*
 * Class Name  : ReminderServiceTest
 * Description : Verifies the ReminderService interface contract and implementation binding.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service;

import com.fundoo.notes.dto.request.ReminderRequestDto;
import com.fundoo.notes.dto.request.ReminderUpdateRequestDto;
import com.fundoo.notes.dto.response.ReminderResponseDto;
import com.fundoo.notes.service.impl.ReminderServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReminderServiceTest {

    @Mock
    private ReminderService reminderService;

    @Test
    void shouldBeInterfaceImplementedByReminderServiceImpl() {
        assertTrue(ReminderService.class.isInterface());
        assertTrue(ReminderService.class.isAssignableFrom(ReminderServiceImpl.class));
    }

    @Test
    void shouldSupportAllReminderContractOperations() {
        LocalDateTime time = LocalDateTime.of(2027, 5, 1, 10, 0);
        LocalDateTime updatedTime = LocalDateTime.of(2027, 5, 2, 11, 0);

        ReminderRequestDto createRequest = new ReminderRequestDto();
        createRequest.setNoteId(10L);
        createRequest.setReminderTime(time);

        ReminderUpdateRequestDto updateRequest = new ReminderUpdateRequestDto();
        updateRequest.setReminderTime(updatedTime);

        ReminderResponseDto created = new ReminderResponseDto(1L, 10L, "Note Title", time);
        ReminderResponseDto updated = new ReminderResponseDto(1L, 10L, "Note Title", updatedTime);

        when(reminderService.createReminder(createRequest, "token")).thenReturn(created);
        when(reminderService.getAllReminders("token")).thenReturn(List.of(created));
        when(reminderService.updateReminder(1L, updateRequest, "token")).thenReturn(updated);

        assertEquals(created, reminderService.createReminder(createRequest, "token"));
        assertEquals(1, reminderService.getAllReminders("token").size());
        assertEquals(updated, reminderService.updateReminder(1L, updateRequest, "token"));

        reminderService.deleteReminder(1L, "token");

        verify(reminderService).createReminder(createRequest, "token");
        verify(reminderService).getAllReminders("token");
        verify(reminderService).updateReminder(1L, updateRequest, "token");
        verify(reminderService).deleteReminder(1L, "token");
    }
}
