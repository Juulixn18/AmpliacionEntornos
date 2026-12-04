package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.junit.Assert.assertThrows;

public final class TaskIdTest {
    @Test
    public void accepts_letters_and_digits() {
        new TaskId("Release2");
    }

    @Test
    public void rejects_blanks_and_special_characters() {
        for (String text : new String[] {"", " ", "a b", "a-b", "a_b", "año", "#1", "a\t"}) {
            assertThrows(text, IllegalArgumentException.class, () -> new TaskId(text));
        }
    }
}
