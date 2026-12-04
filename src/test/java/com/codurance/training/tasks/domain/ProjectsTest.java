package com.codurance.training.tasks.domain;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;

import static java.util.Arrays.asList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class ProjectsTest {
    private Day today = new Day(LocalDate.of(2026, 12, 4));
    private final Projects projects = new Projects(() -> today);
    private final ProjectName home = new ProjectName("home");

    @Before
    public void createProject() {
        projects.add(home);
        projects.addTask(home, new TaskDescription("clean"));
    }

    @Test
    public void numbers_tasks_sequentially() {
        projects.addTask(home, new TaskDescription("cook"));

        assertTrue(projects.contains(new TaskId("1")));
        assertTrue(projects.contains(new TaskId("2")));
        assertFalse(projects.contains(new TaskId("3")));
    }

    @Test
    public void checks_and_unchecks_a_task() {
        projects.check(new TaskId("1"));
        assertEquals(asList("project home", "completed 1 clean", "end"), shown());

        projects.uncheck(new TaskId("1"));
        assertEquals(asList("project home", "pending 1 clean", "end"), shown());
    }

    @Test
    public void a_new_deadline_replaces_the_previous_one() {
        Day newYear = new Day(LocalDate.of(2027, 1, 1));
        projects.schedule(new TaskId("1"), new Deadline("31-12-2026"));
        projects.schedule(new TaskId("1"), new Deadline("01-01-2027"));
        RecordingPresenter presenter = new RecordingPresenter();

        new DueOnView(newYear).show(projects, presenter);

        assertEquals(asList("project home", "pending 1 clean", "end"), presenter.events);
    }

    @Test
    public void deletes_a_task_for_good() {
        projects.delete(new TaskId("1"));

        assertFalse(projects.contains(new TaskId("1")));
        assertEquals(asList("project home", "end"), shown());
    }

    @Test
    public void groups_by_creation_day_oldest_first() {
        today = new Day(LocalDate.of(2026, 12, 1));
        projects.addTask(home, new TaskDescription("earlier"));
        RecordingPresenter presenter = new RecordingPresenter();

        new ByCreationDateView().show(projects, presenter);

        assertEquals(asList("created 01-12-2026", "pending 2 earlier", "end",
                "created 04-12-2026", "pending 1 clean", "end"), presenter.events);
    }

    private Object shown() {
        RecordingPresenter presenter = new RecordingPresenter();
        new ByProjectView().show(projects, presenter);
        return presenter.events;
    }
}
