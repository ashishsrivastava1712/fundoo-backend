package com.fundoo.notes.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Class Name  : LabelTest
 * Description : Tests Label entity constructors, getters, and setters.
 * Author      : Ashish Srivastava
 * Date        : 27/11/2026
 */

class LabelTest {

    @Test
    void shouldCreateLabelUsingParameterizedConstructor() {
        User user = new User("Ashish", "ashish@example.com", "encoded");
        user.setId(1L);

        Label label = new Label("Work", user);

        assertNull(label.getId());
        assertEquals("Work", label.getName());
        assertSame(user, label.getUser());
    }

    @Test
    void shouldSetAndGetAllLabelFields() {
        User user = new User("Ashish", "ashish@example.com", "encoded");
        user.setId(2L);

        Label label = new Label();
        label.setId(15L);
        label.setName("Personal");
        label.setUser(user);

        assertEquals(15L, label.getId());
        assertEquals("Personal", label.getName());
        assertSame(user, label.getUser());
    }

    @Test
    void shouldCreateEmptyLabelWithDefaultConstructor() {
        Label label = new Label();

        assertNull(label.getId());
        assertNull(label.getName());
        assertNull(label.getUser());
    }
}
