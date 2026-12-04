package com.fundoo.notes.controller;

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

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/*
 * Class Name  : BatchJobControllerTest
 * Description : Tests REST endpoint behavior for launching the
 *               Spring Batch note processing job.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

@ExtendWith(MockitoExtension.class)
class BatchJobControllerTest {

    @Mock
    private JobLauncher jobLauncher;

    @Mock
    private Job noteProcessingJob;

    @InjectMocks
    private BatchJobController batchJobController;

    @Test
    void shouldLaunchBatchJobAndReturnExecutionDetails() throws Exception {
        JobInstance jobInstance = mock(JobInstance.class);
        JobExecution jobExecution = mock(JobExecution.class);

        when(jobInstance.getJobName()).thenReturn("noteProcessingJob");
        when(jobExecution.getJobInstance()).thenReturn(jobInstance);
        when(jobExecution.getId()).thenReturn(101L);
        when(jobExecution.getStatus()).thenReturn(BatchStatus.COMPLETED);
        when(jobLauncher.run(eq(noteProcessingJob), any(JobParameters.class)))
                .thenReturn(jobExecution);

        ResponseEntity<Map<String, Object>> response = batchJobController.runBatchJob();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("noteProcessingJob", response.getBody().get("jobName"));
        assertEquals(101L, response.getBody().get("executionId"));
        assertEquals("COMPLETED", response.getBody().get("status"));

        ArgumentCaptor<JobParameters> paramsCaptor = ArgumentCaptor.forClass(JobParameters.class);
        verify(jobLauncher).run(eq(noteProcessingJob), paramsCaptor.capture());
        assertNotNull(paramsCaptor.getValue().getLong("run.id"));
    }

    @Test
    void shouldPropagateExceptionWhenJobLauncherFails() throws Exception {
        when(jobLauncher.run(eq(noteProcessingJob), any(JobParameters.class)))
                .thenThrow(new IllegalStateException("Batch engine unavailable"));

        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> batchJobController.runBatchJob()
        );

        assertEquals("Batch engine unavailable", thrown.getMessage());
    }
}
