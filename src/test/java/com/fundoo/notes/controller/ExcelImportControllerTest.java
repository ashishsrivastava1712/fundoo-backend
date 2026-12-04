package com.fundoo.notes.controller;

import com.fundoo.notes.entity.User;
import com.fundoo.notes.repository.UserRepository;
import com.fundoo.notes.service.TokenService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/*
 * Class Name  : ExcelImportControllerTest
 * Description : Tests ExcelImportController authentication checks,
 *               file validation, job launching, and temp file cleanup.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

@ExtendWith(MockitoExtension.class)
class ExcelImportControllerTest {

    @Mock
    private JobLauncher jobLauncher;

    @Mock
    private Job excelNoteImportJob;

    @Mock
    private TokenService tokenService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ExcelImportController excelImportController;

    @Test
    void shouldReturnUnauthorizedWhenAuthorizationHeaderIsMissingOrMalformed() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "notes.xlsx", "application/octet-stream", "content".getBytes());

        ResponseEntity<Map<String, Object>> nullHeaderResponse =
                excelImportController.importNotes(null, file);
        ResponseEntity<Map<String, Object>> badPrefixResponse =
                excelImportController.importNotes("Basic abc", file);

        assertEquals(HttpStatus.UNAUTHORIZED, nullHeaderResponse.getStatusCode());
        assertEquals("Invalid authorization header", nullHeaderResponse.getBody().get("message"));

        assertEquals(HttpStatus.UNAUTHORIZED, badPrefixResponse.getStatusCode());
        assertEquals("Invalid authorization header", badPrefixResponse.getBody().get("message"));

        verifyNoInteractions(tokenService, userRepository, jobLauncher);
    }

    @Test
    void shouldReturnUnauthorizedWhenTokenIsInvalid() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "notes.xlsx", "application/octet-stream", "content".getBytes());
        when(tokenService.isTokenValid("expired.jwt")).thenReturn(false);

        ResponseEntity<Map<String, Object>> response =
                excelImportController.importNotes("Bearer expired.jwt", file);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid or expired token", response.getBody().get("message"));
        verifyNoInteractions(userRepository, jobLauncher);
    }

    @Test
    void shouldThrowWhenAuthenticatedUserDoesNotExist() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "notes.xlsx", "application/octet-stream", "content".getBytes());
        when(tokenService.isTokenValid("valid.jwt")).thenReturn(true);
        when(tokenService.extractSubject("valid.jwt")).thenReturn("missing@example.com");
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> excelImportController.importNotes("Bearer valid.jwt", file)
        );

        assertEquals("User not found", exception.getMessage());
        verifyNoInteractions(jobLauncher);
    }

    @Test
    void shouldReturnBadRequestWhenUploadedFileIsEmpty() throws Exception {
        User user = new User("Ashish", "ashish@example.com", "encoded");
        user.setId(5L);
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file", "notes.xlsx", "application/octet-stream", new byte[0]);

        when(tokenService.isTokenValid("valid.jwt")).thenReturn(true);
        when(tokenService.extractSubject("valid.jwt")).thenReturn("ashish@example.com");
        when(userRepository.findByEmail("ashish@example.com")).thenReturn(Optional.of(user));

        ResponseEntity<Map<String, Object>> response =
                excelImportController.importNotes("Bearer valid.jwt", emptyFile);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Please upload an Excel file", response.getBody().get("message"));
        verifyNoInteractions(jobLauncher);
    }

    @Test
    void shouldReturnBadRequestWhenFileExtensionIsNotXlsx() throws Exception {
        User user = new User("Ashish", "ashish@example.com", "encoded");
        user.setId(5L);
        MockMultipartFile csvFile = new MockMultipartFile(
                "file", "notes.csv", "text/csv", "Title,Description".getBytes());

        when(tokenService.isTokenValid("valid.jwt")).thenReturn(true);
        when(tokenService.extractSubject("valid.jwt")).thenReturn("ashish@example.com");
        when(userRepository.findByEmail("ashish@example.com")).thenReturn(Optional.of(user));

        ResponseEntity<Map<String, Object>> response =
                excelImportController.importNotes("Bearer valid.jwt", csvFile);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Only .xlsx files are supported", response.getBody().get("message"));
        verifyNoInteractions(jobLauncher);
    }

    @Test
    void shouldExecuteImportJobAndDeleteTemporaryFile() throws Exception {
        User user = new User("Ashish", "ashish@example.com", "encoded");
        user.setId(5L);
        MockMultipartFile xlsxFile = new MockMultipartFile(
                "file", "notes.XLSX", "application/octet-stream", "dummy-xlsx-bytes".getBytes());

        JobInstance jobInstance = mock(JobInstance.class);
        JobExecution jobExecution = mock(JobExecution.class);

        when(tokenService.isTokenValid("valid.jwt")).thenReturn(true);
        when(tokenService.extractSubject("valid.jwt")).thenReturn("ashish@example.com");
        when(userRepository.findByEmail("ashish@example.com")).thenReturn(Optional.of(user));
        when(jobInstance.getJobName()).thenReturn("excelNoteImportJob");
        when(jobExecution.getJobInstance()).thenReturn(jobInstance);
        when(jobExecution.getId()).thenReturn(202L);
        when(jobExecution.getStatus()).thenReturn(BatchStatus.COMPLETED);
        when(jobLauncher.run(eq(excelNoteImportJob), any(JobParameters.class)))
                .thenReturn(jobExecution);

        ResponseEntity<Map<String, Object>> response =
                excelImportController.importNotes("Bearer valid.jwt", xlsxFile);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Excel import job executed", response.getBody().get("message"));
        assertEquals("excelNoteImportJob", response.getBody().get("jobName"));
        assertEquals(202L, response.getBody().get("executionId"));
        assertEquals("COMPLETED", response.getBody().get("status"));

        ArgumentCaptor<JobParameters> paramsCaptor = ArgumentCaptor.forClass(JobParameters.class);
        verify(jobLauncher).run(eq(excelNoteImportJob), paramsCaptor.capture());

        JobParameters captured = paramsCaptor.getValue();
        String tempPath = captured.getString("filePath");
        assertNotNull(tempPath);
        assertTrue(tempPath.endsWith(".xlsx"));
        assertEquals(5L, captured.getLong("userId"));
        assertNotNull(captured.getLong("run.id"));
        assertFalse(Files.exists(Path.of(tempPath)));
    }
}
