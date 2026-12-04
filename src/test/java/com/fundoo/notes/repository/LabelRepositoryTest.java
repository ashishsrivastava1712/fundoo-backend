/*
 * Class Name  : LabelRepositoryTest
 * Description : Tests LabelRepository database operations including
 *               ordered lookup, ownership lookup and case-insensitive existence checks.
 * Author      : Ashish Srivastava
 * Date        : 04/12/2026
 */

package com.fundoo.notes.repository;

import com.fundoo.notes.entity.Label;
import com.fundoo.notes.entity.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class LabelRepositoryTest {

    @Autowired
    private LabelRepository labelRepository;

    @Autowired
    private UserRepository userRepository;

    private User createTestUser() {
        User user = new User();
        user.setFirstName("Ashish");
        user.setEmail("ashish-" + UUID.randomUUID() + "@example.com");
        user.setPassword("testPassword");
        return userRepository.save(user);
    }

    @Test
    void shouldSaveLabelSuccessfully() {
        User user = createTestUser();

        Label saved = labelRepository.save(new Label("Work", user));

        assertNotNull(saved.getId());
        assertEquals("Work", saved.getName());
        assertEquals(user.getId(), saved.getUser().getId());
    }

    @Test
    void shouldFindLabelsByUserIdOrderedByNameAsc() {
        User user = createTestUser();
        User otherUser = createTestUser();

        labelRepository.save(new Label("Work", user));
        labelRepository.save(new Label("Archive", user));
        labelRepository.save(new Label("Personal", user));
        labelRepository.save(new Label("OtherUserLabel", otherUser));

        List<Label> labels = labelRepository.findByUserIdOrderByNameAsc(user.getId());

        assertEquals(3, labels.size());
        assertEquals("Archive", labels.get(0).getName());
        assertEquals("Personal", labels.get(1).getName());
        assertEquals("Work", labels.get(2).getName());
    }

    @Test
    void shouldFindLabelByIdAndUserId() {
        User owner = createTestUser();
        User otherUser = createTestUser();

        Label saved = labelRepository.save(new Label("Important", owner));

        Optional<Label> ownedResult = labelRepository.findByIdAndUserId(saved.getId(), owner.getId());
        Optional<Label> otherResult = labelRepository.findByIdAndUserId(saved.getId(), otherUser.getId());

        assertTrue(ownedResult.isPresent());
        assertEquals("Important", ownedResult.get().getName());
        assertTrue(otherResult.isEmpty());
    }

    @Test
    void shouldCheckExistsByUserIdAndNameIgnoreCase() {
        User user = createTestUser();
        User otherUser = createTestUser();

        labelRepository.save(new Label("Finance", user));

        assertTrue(labelRepository.existsByUserIdAndNameIgnoreCase(user.getId(), "finance"));
        assertTrue(labelRepository.existsByUserIdAndNameIgnoreCase(user.getId(), "FINANCE"));
        assertFalse(labelRepository.existsByUserIdAndNameIgnoreCase(user.getId(), "Travel"));
        assertFalse(labelRepository.existsByUserIdAndNameIgnoreCase(otherUser.getId(), "Finance"));
    }
}
