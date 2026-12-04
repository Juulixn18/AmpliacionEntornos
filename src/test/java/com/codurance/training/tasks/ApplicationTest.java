package com.codurance.training.tasks;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import com.codurance.training.tasks.domain.Day;
import org.junit.After;
import org.junit.Test;

import static java.lang.System.lineSeparator;
import static org.junit.Assert.assertEquals;

/** Pruebas de sistema: fijan la entrada y salida por consola. */
public final class ApplicationTest {
    private static final String PROMPT = "> ";
    private static final Day TODAY = new Day(LocalDate.of(2026, 12, 4));

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;

    @After
    public void restoreConsole() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    @Test
    public void shows_nothing_when_there_are_no_projects() {
        assertEquals(PROMPT + PROMPT, session("view by project"));
    }

    @Test
    public void adds_projects_and_tasks_and_toggles_them() {
        String output = session(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "add project training",
                "add task training SOLID",
                "check 1",
                "check 3",
                "uncheck 3",
                "view by project");

        assertEquals(prompts(8) + PROMPT + lines(
                "secrets",
                "    [x] 1: Eat more donuts.",
                "    [ ] 2: Destroy all humans.",
                "",
                "training",
                "    [ ] 3: SOLID",
                "") + PROMPT, output);
    }

    @Test
    public void adding_an_existing_project_again_empties_it_but_keeps_its_position() {
        String output = session(
                "add project a",
                "add project b",
                "add task a first",
                "add project a",
                "view by project");

        assertEquals(prompts(4) + PROMPT + lines("a", "", "b", "") + PROMPT, output);
    }

    @Test
    public void rejects_a_task_for_an_unknown_project_without_consuming_an_id() {
        String output = session(
                "add task nowhere something",
                "add project p",
                "add task p real",
                "view by project");

        assertEquals(PROMPT + lines("Could not find a project with the name \"nowhere\".")
                + prompts(2) + PROMPT + lines("p", "    [ ] 1: real", "") + PROMPT, output);
    }

    @Test
    public void reports_an_unknown_task_when_checking_or_unchecking() {
        assertEquals(PROMPT + lines("Could not find a task with an ID of 7.")
                        + PROMPT + lines("Could not find a task with an ID of 8.")
                        + PROMPT,
                session("check 7", "uncheck 8"));
    }

    @Test
    public void shows_help() {
        assertEquals(PROMPT + lines(
                "Commands:",
                "  view by date|deadline|project",
                "  add project <project name>",
                "  add task <project name> [--id <task ID>] <task description>",
                "  check <task ID>",
                "  uncheck <task ID>",
                "  deadline <task ID> <date>",
                "  today",
                "  delete <task ID>",
                "") + PROMPT, session("help"));
    }

    @Test
    public void rejects_unknown_commands() {
        assertEquals(PROMPT + lines("I don't know what the command \"dance\" is.") + PROMPT,
                session("dance now"));
    }

    @Test
    public void accepts_a_deadline_for_an_existing_task_silently() {
        assertEquals(prompts(3) + PROMPT,
                session("add project p", "add task p x", "deadline 1 31-12-2026"));
    }

    @Test
    public void rejects_invalid_deadline_requests() {
        assertEquals(PROMPT + lines("Could not find a task with an ID of 9.")
                        + PROMPT + lines("\"31-02-2026\" is not a valid date. Use dd-MM-yyyy.")
                        + PROMPT + lines("Usage: deadline <task ID> <date>")
                        + PROMPT,
                session("deadline 9 01-01-2027", "deadline 9 31-02-2026", "deadline 9"));
    }

    @Test
    public void shows_only_pending_tasks_due_today() {
        String output = session(
                "add project p",
                "add project empty",
                "add task p due today",
                "add task p due tomorrow",
                "add task p done today",
                "add task p no deadline",
                "add task empty other",
                "deadline 1 04-12-2026",
                "deadline 2 05-12-2026",
                "deadline 3 04-12-2026",
                "check 3",
                "today");

        assertEquals(prompts(11) + PROMPT + lines("p", "    [ ] 1: due today", "") + PROMPT, output);
    }

    @Test
    public void accepts_custom_ids_and_skips_them_when_numbering() {
        String output = session(
                "add project p",
                "add task p --id 1 taken by hand",
                "add task p --id Abc9 custom",
                "add task p automatic",
                "check Abc9",
                "view by project");

        assertEquals(prompts(5) + PROMPT + lines(
                "p",
                "    [ ] 1: taken by hand",
                "    [x] Abc9: custom",
                "    [ ] 2: automatic",
                "") + PROMPT, output);
    }

    @Test
    public void rejects_invalid_or_duplicated_ids() {
        String output = session(
                "add project p",
                "add task p --id a_b x",
                "add task p --id a x",
                "add task p --id a y",
                "add task p --id b",
                "check a b",
                "check abc");

        assertEquals(PROMPT
                + PROMPT + lines("\"a_b\" is not a valid ID. Use only letters and digits.")
                + PROMPT
                + PROMPT + lines("There is already a task with an ID of a.")
                + PROMPT + lines("Usage: add task <project name> --id <task ID> <task description>")
                + PROMPT + lines("\"a b\" is not a valid ID. Use only letters and digits.")
                + PROMPT + lines("Could not find a task with an ID of abc.")
                + PROMPT, output);
    }

    @Test
    public void deletes_a_task_and_never_reuses_its_number() {
        String output = session(
                "add project p",
                "add task p first",
                "delete 1",
                "add task p second",
                "delete 1",
                "delete",
                "view by project");

        assertEquals(prompts(4)
                + PROMPT + lines("Could not find a task with an ID of 1.")
                + PROMPT + lines("Usage: delete <task ID>")
                + PROMPT + lines("p", "    [ ] 2: second", "") + PROMPT, output);
    }

    @Test
    public void the_old_show_command_no_longer_exists() {
        assertEquals(PROMPT + lines("I don't know what the command \"show\" is.") + PROMPT,
                session("show"));
    }

    @Test
    public void views_tasks_by_deadline_with_unscheduled_ones_last() {
        String output = session(
                "add project a",
                "add project b",
                "add task a someday",
                "add task a later",
                "add task b sooner",
                "deadline 2 01-01-2027",
                "deadline 3 31-12-2026",
                "view by deadline");

        assertEquals(prompts(7) + PROMPT + lines(
                "31-12-2026", "    [ ] 3: sooner", "",
                "01-01-2027", "    [ ] 2: later", "",
                "No deadline", "    [ ] 1: someday", "") + PROMPT, output);
    }

    @Test
    public void views_tasks_by_creation_date() {
        String output = session("add project a", "add task a x", "check 1", "view by date");

        assertEquals(prompts(3) + PROMPT + lines("04-12-2026", "    [x] 1: x", "") + PROMPT, output);
    }

    @Test
    public void explains_how_to_use_view() {
        String usage = lines("Usage: view by date|deadline|project");

        assertEquals(PROMPT + usage + PROMPT + usage + PROMPT, session("view", "view by colour"));
    }

    /** Ejecuta los comandos seguidos de "quit" y devuelve todo lo impreso. */
    private String session(String... commands) {
        StringBuilder input = new StringBuilder();
        for (String command : commands) {
            input.append(command).append('\n');
        }
        input.append("quit\n");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setIn(new ByteArrayInputStream(input.toString().getBytes()));
        System.setOut(new PrintStream(output));
        new TaskList(() -> TODAY).run();
        return output.toString();
    }

    private static String prompts(int count) {
        StringBuilder prompts = new StringBuilder();
        for (int i = 0; i < count; i++) {
            prompts.append(PROMPT);
        }
        return prompts.toString();
    }

    private static String lines(String... lines) {
        StringBuilder text = new StringBuilder();
        for (String line : lines) {
            text.append(line).append(lineSeparator());
        }
        return text.toString();
    }
}
