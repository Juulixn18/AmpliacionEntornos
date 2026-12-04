package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class DeadlineTest {
    @Test
    public void keeps_its_written_form() {
        assertEquals("29-02-2028", new Deadline("29-02-2028").toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejects_dates_that_do_not_exist() {
        new Deadline("29-02-2027");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejects_other_formats() {
        new Deadline("2027-01-01");
    }
}
