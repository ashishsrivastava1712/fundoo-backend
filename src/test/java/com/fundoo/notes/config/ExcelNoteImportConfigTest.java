package com.fundoo.notes.config;

import com.fundoo.notes.dto.request.NoteExcelRow;
import com.fundoo.notes.entity.Note;
import com.fundoo.notes.entity.User;
import com.fundoo.notes.repository.NoteRepository;
import com.fundoo.notes.repository.UserRepository;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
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

import java.io.FileOutputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
 * Class Name  : ExcelNoteImportConfigTest
 * Description : Tests ExcelNoteImportConfig reader, processor,
 *               writer, step, and job definitions.
 * Author      : Ashish Srivastava
 * Date        : 16/11/2026
 */

@ExtendWith(MockitoExtension.class)
class ExcelNoteImportConfigTest {

    private final ExcelNoteImportConfig config = new ExcelNoteImportConfig();

    @Mock
    private UserRepository userRepository;

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private PlatformTransactionManager transactionManager;

    @Mock
    private ItemReader<NoteExcelRow> mockReader;

    @Mock
    private ItemProcessor<NoteExcelRow, Note> mockProcessor;

    @Mock
    private ItemWriter<Note> mockWriter;

    @Mock
    private Step mockStep;

    @Test
    void shouldReadNonEmptyRowsAndSkipHeaderAndBlankRows(@TempDir Path tempDir) throws Exception {
        Path excelFile = tempDir.resolve("notes.xlsx");

        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream out = new FileOutputStream(excelFile.toFile())) {
            Sheet sheet = workbook.createSheet("Notes");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Title");
            header.createCell(1).setCellValue("Description");

            Row row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue("  Java Notes  ");
            row1.createCell(1).setCellValue("  Spring Boot  ");

            Row emptyRow = sheet.createRow(2);
            emptyRow.createCell(0).setCellValue("   ");
            emptyRow.createCell(1).setCellValue("");

            Row row2 = sheet.createRow(3);
            row2.createCell(0).setCellValue("Docker");
            row2.createCell(1).setCellValue("Containers");

            workbook.write(out);
        }

        ItemReader<NoteExcelRow> reader = config.excelNoteReader(excelFile.toString());

        NoteExcelRow first = reader.read();
        NoteExcelRow second = reader.read();
        NoteExcelRow end = reader.read();

        assertEquals(new NoteExcelRow("Java Notes", "Spring Boot"), first);
        assertEquals(new NoteExcelRow("Docker", "Containers"), second);
        assertNull(end);
    }

    @Test
    void shouldReturnNullImmediatelyWhenExcelContainsOnlyHeader(@TempDir Path tempDir) throws Exception {
        Path excelFile = tempDir.resolve("header-only.xlsx");

        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream out = new FileOutputStream(excelFile.toFile())) {
            Sheet sheet = workbook.createSheet("Notes");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Title");
            header.createCell(1).setCellValue("Description");
            workbook.write(out);
        }

        ItemReader<NoteExcelRow> reader = config.excelNoteReader(excelFile.toString());

        assertNull(reader.read());
    }

    @Test
    void shouldConvertValidExcelRowIntoNoteEntity() throws Exception {
        User user = new User("Ashish", "ashish@example.com", "encoded");
        user.setId(7L);

        when(userRepository.findById(7L)).thenReturn(Optional.of(user));

        ItemProcessor<NoteExcelRow, Note> processor =
                config.excelNoteProcessor(userRepository, 7L);

        Note note = processor.process(new NoteExcelRow("  Meeting Notes  ", "Discuss roadmap"));

        assertNotNull(note);
        assertEquals("Meeting Notes", note.getTitle());
        assertEquals("Discuss roadmap", note.getDescription());
        assertSame(user, note.getUser());
    }

    @Test
    void shouldSkipRowsWithMissingBlankOrOversizedTitles() throws Exception {
        ItemProcessor<NoteExcelRow, Note> processor =
                config.excelNoteProcessor(userRepository, 7L);

        assertNull(processor.process(new NoteExcelRow(null, "Desc")));
        assertNull(processor.process(new NoteExcelRow("   ", "Desc")));
        assertNull(processor.process(new NoteExcelRow("A".repeat(256), "Desc")));

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldThrowWhenUserNotFoundDuringProcessing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ItemProcessor<NoteExcelRow, Note> processor =
                config.excelNoteProcessor(userRepository, 99L);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> processor.process(new NoteExcelRow("Valid Title", "Valid Desc"))
        );

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void shouldSaveChunkItemsViaNoteRepository() throws Exception {
        User user = new User("Ashish", "ashish@example.com", "encoded");
        Note note1 = new Note("Title 1", "Desc 1", user);
        Note note2 = new Note("Title 2", "Desc 2", user);
        Chunk<Note> chunk = new Chunk<>(List.of(note1, note2));

        ItemWriter<Note> writer = config.excelNoteWriter(noteRepository);
        writer.write(chunk);

        verify(noteRepository).saveAll(chunk.getItems());
    }

    @Test
    void shouldBuildExcelImportStepAndJob() {
        assertTrue(ExcelNoteImportConfig.class.isAnnotationPresent(Configuration.class));

        Step step = config.excelNoteImportStep(
                jobRepository,
                transactionManager,
                mockReader,
                mockProcessor,
                mockWriter
        );

        assertNotNull(step);
        assertEquals("excelNoteImportStep", step.getName());

        Job job = config.excelNoteImportJob(jobRepository, mockStep);

        assertNotNull(job);
        assertEquals("excelNoteImportJob", job.getName());
    }
}
