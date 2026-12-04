package com.fundoo.notes.controller;

import com.fundoo.notes.dto.request.LabelRequestDto;
import com.fundoo.notes.dto.response.LabelResponseDto;
import com.fundoo.notes.service.LabelService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
 * Class Name  : LabelControllerTest
 * Description : Tests REST controller endpoints for label CRUD
 *               and note-label assignment operations.
 * Author      : Ashish Srivastava
 * Date        : 27/11/2026
 */

@ExtendWith(MockitoExtension.class)
class LabelControllerTest {

    private static final String TOKEN = "Bearer sample.jwt.token";

    @Mock
    private LabelService labelService;

    @InjectMocks
    private LabelController labelController;

    @Test
    void shouldReturnCreatedWhenLabelIsCreated() {
        LabelRequestDto request = new LabelRequestDto();
        request.setName("Work");
        LabelResponseDto response = new LabelResponseDto(1L, "Work");

        when(labelService.createLabel(request, TOKEN)).thenReturn(response);

        ResponseEntity<LabelResponseDto> result = labelController.createLabel(request, TOKEN);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertSame(response, result.getBody());
        verify(labelService).createLabel(request, TOKEN);
    }

    @Test
    void shouldReturnOkWhenFetchingAllLabels() {
        List<LabelResponseDto> labels = List.of(
                new LabelResponseDto(1L, "Work"),
                new LabelResponseDto(2L, "Personal")
        );
        when(labelService.getAllLabels(TOKEN)).thenReturn(labels);

        ResponseEntity<List<LabelResponseDto>> result = labelController.getAllLabels(TOKEN);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(2, result.getBody().size());
        verify(labelService).getAllLabels(TOKEN);
    }

    @Test
    void shouldReturnOkWhenUpdatingLabel() {
        LabelRequestDto request = new LabelRequestDto();
        request.setName("Updated");
        LabelResponseDto response = new LabelResponseDto(1L, "Updated");

        when(labelService.updateLabel(1L, request, TOKEN)).thenReturn(response);

        ResponseEntity<LabelResponseDto> result = labelController.updateLabel(1L, request, TOKEN);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertSame(response, result.getBody());
        verify(labelService).updateLabel(1L, request, TOKEN);
    }

    @Test
    void shouldReturnOkMessageWhenDeletingLabel() {
        ResponseEntity<Map<String, String>> result = labelController.deleteLabel(1L, TOKEN);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("Label deleted successfully", result.getBody().get("message"));
        verify(labelService).deleteLabel(1L, TOKEN);
    }

    @Test
    void shouldReturnOkMessageWhenAssigningLabelToNote() {
        ResponseEntity<Map<String, String>> result = labelController.assignLabel(1L, 10L, TOKEN);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("Label assigned successfully", result.getBody().get("message"));
        verify(labelService).assignLabelToNote(1L, 10L, TOKEN);
    }

    @Test
    void shouldReturnOkMessageWhenRemovingLabelFromNote() {
        ResponseEntity<Map<String, String>> result = labelController.removeLabel(1L, 10L, TOKEN);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("Label removed successfully", result.getBody().get("message"));
        verify(labelService).removeLabelFromNote(1L, 10L, TOKEN);
    }
}
