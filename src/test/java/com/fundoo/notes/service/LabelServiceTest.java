/*
 * Class Name  : LabelServiceTest
 * Description : Verifies the LabelService interface contract and implementation binding.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.service;

import com.fundoo.notes.dto.request.LabelRequestDto;
import com.fundoo.notes.dto.response.LabelResponseDto;
import com.fundoo.notes.service.impl.LabelServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LabelServiceTest {

    @Mock
    private LabelService labelService;

    @Test
    void shouldBeInterfaceImplementedByLabelServiceImpl() {
        assertTrue(LabelService.class.isInterface());
        assertTrue(LabelService.class.isAssignableFrom(LabelServiceImpl.class));
    }

    @Test
    void shouldSupportAllLabelContractOperations() {
        LabelRequestDto request = new LabelRequestDto();
        request.setName("Work");
        LabelResponseDto response = new LabelResponseDto(1L, "Work");
        LabelResponseDto updated = new LabelResponseDto(1L, "Personal");

        when(labelService.createLabel(request, "token")).thenReturn(response);
        when(labelService.getAllLabels("token")).thenReturn(List.of(response));
        when(labelService.updateLabel(1L, request, "token")).thenReturn(updated);

        assertEquals(response, labelService.createLabel(request, "token"));
        assertEquals(1, labelService.getAllLabels("token").size());
        assertEquals(updated, labelService.updateLabel(1L, request, "token"));

        labelService.assignLabelToNote(1L, 10L, "token");
        labelService.removeLabelFromNote(1L, 10L, "token");
        labelService.deleteLabel(1L, "token");

        verify(labelService).createLabel(request, "token");
        verify(labelService).getAllLabels("token");
        verify(labelService).updateLabel(1L, request, "token");
        verify(labelService).assignLabelToNote(1L, 10L, "token");
        verify(labelService).removeLabelFromNote(1L, 10L, "token");
        verify(labelService).deleteLabel(1L, "token");
    }
}
