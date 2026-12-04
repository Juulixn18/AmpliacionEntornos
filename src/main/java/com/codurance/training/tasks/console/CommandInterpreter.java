package com.codurance.training.tasks.console;

import com.codurance.training.tasks.domain.ByCreationDateView;
import com.codurance.training.tasks.domain.ByDeadlineView;
import com.codurance.training.tasks.domain.ByProjectView;
import com.codurance.training.tasks.domain.Calendar;
import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.DueOnView;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.Projects;
import com.codurance.training.tasks.domain.TaskDescription;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.TaskView;

import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Traduce líneas de texto a operaciones del dominio. */
public final class CommandInterpreter {
    private static final String ID_OPTION = "--id";

    private final Map<String, TaskView> views = new LinkedHashMap<>();
    private final Projects projects;
    private final PrintWriter out;
    private final Calendar calendar;
    private final ConsolePresenter presenter;

    public CommandInterpreter(PrintWriter out, Calendar calendar) {
        this.out = out;
        this.calendar = calendar;
        this.projects = new Projects(calendar);
        views.put("date", new ByCreationDateView());
        views.put("deadline", new ByDeadlineView());
        views.put("project", new ByProjectView());
        this.presenter = new ConsolePresenter(out);
    }

    public void execute(String commandLine) {
        String[] commandRest = commandLine.split(" ", 2);
        String command = commandRest[0];
        switch (command) {
            case "view":
                view(commandRest);
                break;
            case "add":
                add(commandRest[1]);
                break;
            case "check":
                withTask(commandRest[1], projects::check);
                break;
            case "uncheck":
                withTask(commandRest[1], projects::uncheck);
                break;
            case "delete":
                delete(commandRest);
                break;
            case "deadline":
                deadline(commandRest);
                break;
            case "today":
                new DueOnView(calendar.today()).show(projects, presenter);
                break;
            case "help":
                help();
                break;
            default:
                error(command);
                break;
        }
    }

    private void view(String[] commandRest) {
        String[] words = commandRest.length < 2 ? new String[0] : commandRest[1].split(" ");
        if (words.length != 2 || !words[0].equals("by") || !views.containsKey(words[1])) {
            out.println("Usage: view by date|deadline|project");
            return;
        }
        views.get(words[1]).show(projects, presenter);
    }

    private void delete(String[] commandRest) {
        if (commandRest.length < 2) {
            out.println("Usage: delete <task ID>");
            return;
        }
        withTask(commandRest[1], projects::delete);
    }

    private void deadline(String[] commandRest) {
        String[] arguments = commandRest.length < 2 ? new String[0] : commandRest[1].split(" ");
        if (arguments.length != 2) {
            out.println("Usage: deadline <task ID> <date>");
            return;
        }
        reportingInvalidInput(() -> {
            Deadline deadline = new Deadline(arguments[1]);
            withTask(arguments[0], task -> projects.schedule(task, deadline));
        });
    }

    private void add(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String subcommand = subcommandRest[0];
        if (subcommand.equals("project")) {
            projects.add(new ProjectName(subcommandRest[1]));
        } else if (subcommand.equals("task")) {
            String[] projectTask = subcommandRest[1].split(" ", 2);
            addTask(new ProjectName(projectTask[0]), projectTask[1]);
        }
    }

    /** El texto es "[--id <ID>] <descripción>". */
    private void addTask(ProjectName project, String text) {
        if (!projects.contains(project)) {
            out.printf("Could not find a project with the name \"%s\".%n", project);
            return;
        }
        String[] words = text.split(" ", 3);
        if (!words[0].equals(ID_OPTION)) {
            projects.addTask(project, new TaskDescription(text));
        } else if (words.length < 3) {
            out.println("Usage: add task <project name> --id <task ID> <task description>");
        } else {
            reportingInvalidInput(() ->
                    projects.addTask(project, new TaskId(words[1]), new TaskDescription(words[2])));
        }
    }

    private void withTask(String idText, Consumer<TaskId> action) {
        reportingInvalidInput(() -> {
            TaskId id = new TaskId(idText);
            if (projects.contains(id)) {
                action.accept(id);
            } else {
                out.printf("Could not find a task with an ID of %s.%n", id);
            }
        });
    }

    private void reportingInvalidInput(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException invalid) {
            out.println(invalid.getMessage());
        }
    }

    private void help() {
        out.println("Commands:");
        out.println("  view by date|deadline|project");
        out.println("  add project <project name>");
        out.println("  add task <project name> [--id <task ID>] <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  deadline <task ID> <date>");
        out.println("  today");
        out.println("  delete <task ID>");
        out.println();
    }

    private void error(String command) {
        out.printf("I don't know what the command \"%s\" is.%n", command);
    }
}
