/*
 * Class Name  : ReminderRepositoryTest
 * Description : Tests ReminderRepository database operations including
 *               chronological lookup, ownership lookup, note lookup and deletion.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.repository;

import com.fundoo.notes.entity.Note;
import com.fundoo.notes.entity.Reminder;
import com.fundoo.notes.entity.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class ReminderRepositoryTest {

    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private UserRepository userRepository;

    private User createTestUser() {
        User user = new User();
        user.setFirstName("Ashish");
        user.setEmail("ashish-" + UUID.randomUUID() + "@example.com");
        user.setPassword("testPassword");
        return userRepository.save(user);
    }

    private Note createTestNote(String title, User user) {
        return noteRepository.save(new Note(title, "Description for " + title, user));
    }

    @Test
    void shouldSaveReminderSuccessfully() {
        User user = createTestUser();
        Note note = createTestNote("Standup Meeting", user);
        LocalDateTime reminderTime = LocalDateTime.of(2027, 1, 15, 10, 0);

        Reminder saved = reminderRepository.save(new Reminder(reminderTime, note, user));

        assertNotNull(saved.getId());
        assertEquals(reminderTime, saved.getReminderTime());
        assertEquals(note.getId(), saved.getNote().getId());
        assertEquals(user.getId(), saved.getUser().getId());
    }

    @Test
    void shouldFindRemindersByUserIdOrderedByReminderTimeAsc() {
        User user = createTestUser();
        User otherUser = createTestUser();

        Note note1 = createTestNote("Later Task", user);
        Note note2 = createTestNote("Earlier Task", user);
        Note otherNote = createTestNote("Other User Task", otherUser);

        LocalDateTime later = LocalDateTime.of(2027, 2, 10, 15, 30);
        LocalDateTime earlier = LocalDateTime.of(2027, 2, 10, 9, 0);

        reminderRepository.save(new Reminder(later, note1, user));
        reminderRepository.save(new Reminder(earlier, note2, user));
        reminderRepository.save(new Reminder(earlier.minusHours(1), otherNote, otherUser));

        List<Reminder> reminders = reminderRepository.findByUserIdOrderByReminderTimeAsc(user.getId());

        assertEquals(2, reminders.size());
        assertEquals(note2.getId(), reminders.get(0).getNote().getId());
        assertEquals(note1.getId(), reminders.get(1).getNote().getId());
    }

    @Test
    void shouldFindReminderByIdAndUserId() {
        User owner = createTestUser();
        User otherUser = createTestUser();
        Note note = createTestNote("Doctor Appointment", owner);

        Reminder saved = reminderRepository.save(
                new Reminder(LocalDateTime.of(2027, 3, 1, 11, 0), note, owner)
        );

        Optional<Reminder> ownedResult = reminderRepository.findByIdAndUserId(saved.getId(), owner.getId());
        Optional<Reminder> otherResult = reminderRepository.findByIdAndUserId(saved.getId(), otherUser.getId());

        assertTrue(ownedResult.isPresent());
        assertEquals(saved.getId(), ownedResult.get().getId());
        assertTrue(otherResult.isEmpty());
    }

    @Test
    void shouldFindAndDeleteReminderByNoteId() {
        User user = createTestUser();
        Note note = createTestNote("Pay Rent", user);
        LocalDateTime time = LocalDateTime.of(2027, 4, 1, 8, 30);

        reminderRepository.save(new Reminder(time, note, user));

        Optional<Reminder> found = reminderRepository.findByNoteId(note.getId());
        assertTrue(found.isPresent());
        assertEquals(time, found.get().getReminderTime());

        reminderRepository.deleteByNoteId(note.getId());
        reminderRepository.flush();

        assertTrue(reminderRepository.findByNoteId(note.getId()).isEmpty());
    }
}
