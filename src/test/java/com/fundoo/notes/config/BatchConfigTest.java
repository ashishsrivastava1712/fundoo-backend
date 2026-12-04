package com.fundoo.notes.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : BatchConfigTest
 * Description : Tests Spring Batch reader, processor, writer,
 *               step, and job bean definitions in BatchConfig.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

@ExtendWith(MockitoExtension.class)
class BatchConfigTest {

    private final BatchConfig batchConfig = new BatchConfig();

    @Mock
    private JobRepository jobRepository;

    @Mock
    private PlatformTransactionManager transactionManager;

    @Mock
    private Step mockStep;

    @Test
    void shouldDeclareConfigurationAnnotation() {
        assertTrue(BatchConfig.class.isAnnotationPresent(Configuration.class));
    }

    @Test
    void shouldReadExpectedStaticItemsInOrder() throws Exception {
        ItemReader<String> reader = batchConfig.itemReader();

        List<String> items = new ArrayList<>();
        String item;
        while ((item = reader.read()) != null) {
            items.add(item);
        }

        assertEquals(
                List.of(
                        "Fundoo Notes",
                        "Spring Boot",
                        "Spring Batch",
                        "Redis Cache",
                        "RabbitMQ Messaging"
                ),
                items
        );
    }

    @Test
    void shouldTransformItemToUppercaseInProcessor() throws Exception {
        ItemProcessor<String, String> processor = batchConfig.itemProcessor();

        assertEquals("FUNDOO NOTES", processor.process("Fundoo Notes"));
        assertEquals("SPRING BATCH", processor.process("spring batch"));
    }

    @Test
    void shouldWriteChunkItemsWithoutError() {
        ItemWriter<String> writer = batchConfig.itemWriter();
        Chunk<String> chunk = Chunk.of("FUNDOO NOTES", "SPRING BOOT");

        assertDoesNotThrow(() -> writer.write(chunk));
    }

    @Test
    void shouldBuildNoteProcessingStepAndJob() {
        Step step = batchConfig.noteProcessingStep(
                jobRepository,
                transactionManager,
                batchConfig.itemReader(),
                batchConfig.itemProcessor(),
                batchConfig.itemWriter()
        );

        assertNotNull(step);
        assertEquals("noteProcessingStep", step.getName());

        Job job = batchConfig.noteProcessingJob(jobRepository, mockStep);

        assertNotNull(job);
        assertEquals("noteProcessingJob", job.getName());
    }
}
