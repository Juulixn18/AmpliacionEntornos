package com.codurance.training.tasks.console;

import com.codurance.training.tasks.domain.Calendar;
import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.Projects;
import com.codurance.training.tasks.domain.TaskDescription;
import com.codurance.training.tasks.domain.TaskId;

import java.io.PrintWriter;
import java.util.function.Consumer;

/** Traduce líneas de texto a operaciones del dominio. */
public final class CommandInterpreter {
    private final Projects projects = new Projects();
    private final PrintWriter out;
    private final Calendar calendar;
    private final ConsolePresenter presenter;

    public CommandInterpreter(PrintWriter out, Calendar calendar) {
        this.out = out;
        this.calendar = calendar;
        this.presenter = new ConsolePresenter(out);
    }

    public void execute(String commandLine) {
        String[] commandRest = commandLine.split(" ", 2);
        String command = commandRest[0];
        switch (command) {
            case "show":
                projects.showOn(presenter);
                break;
            case "add":
                add(commandRest[1]);
                break;
            case "check":
                withTask(new TaskId(commandRest[1]), projects::check);
                break;
            case "uncheck":
                withTask(new TaskId(commandRest[1]), projects::uncheck);
                break;
            case "deadline":
                deadline(commandRest);
                break;
            case "today":
                projects.showDueOn(calendar.today(), presenter);
                break;
            case "help":
                help();
                break;
            default:
                error(command);
                break;
        }
    }

    private void deadline(String[] commandRest) {
        String[] arguments = commandRest.length < 2 ? new String[0] : commandRest[1].split(" ");
        if (arguments.length != 2) {
            out.println("Usage: deadline <task ID> <date>");
            return;
        }
        try {
            TaskId id = new TaskId(arguments[0]);
            Deadline deadline = new Deadline(arguments[1]);
            withTask(id, task -> projects.schedule(task, deadline));
        } catch (IllegalArgumentException invalid) {
            out.println(invalid.getMessage());
        }
    }

    private void add(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String subcommand = subcommandRest[0];
        if (subcommand.equals("project")) {
            projects.add(new ProjectName(subcommandRest[1]));
        } else if (subcommand.equals("task")) {
            String[] projectTask = subcommandRest[1].split(" ", 2);
            addTask(new ProjectName(projectTask[0]), new TaskDescription(projectTask[1]));
        }
    }

    private void addTask(ProjectName project, TaskDescription description) {
        if (!projects.contains(project)) {
            out.printf("Could not find a project with the name \"%s\".%n", project);
            return;
        }
        projects.addTask(project, description);
    }

    private void withTask(TaskId id, Consumer<TaskId> action) {
        if (!projects.contains(id)) {
            out.printf("Could not find a task with an ID of %s.%n", id);
            return;
        }
        action.accept(id);
    }

    private void help() {
        out.println("Commands:");
        out.println("  show");
        out.println("  add project <project name>");
        out.println("  add task <project name> <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  deadline <task ID> <date>");
        out.println("  today");
        out.println();
    }

    private void error(String command) {
        out.printf("I don't know what the command \"%s\" is.%n", command);
    }
}
