package com.codurance.training.tasks.domain;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

/** Raíz del modelo: los proyectos, en orden de creación, y sus tareas. */
public final class Projects {
    private final Map<ProjectName, Project> projects = new LinkedHashMap<>();
    private final TaskIdSequence ids = new TaskIdSequence();

    /** Crear un proyecto que ya existe lo deja vacío. */
    public void add(ProjectName name) {
        projects.put(name, new Project(name));
    }

    public boolean contains(ProjectName name) {
        return projects.containsKey(name);
    }

    public boolean contains(TaskId id) {
        return find(id).isPresent();
    }

    public void addTask(ProjectName name, TaskDescription description) {
        while (contains(ids.next())) {
            ids.advance();
        }
        addTask(name, ids.next(), description);
        ids.advance();
    }

    public void addTask(ProjectName name, TaskId id, TaskDescription description) {
        Project project = Objects.requireNonNull(projects.get(name), "Unknown project");
        if (contains(id)) {
            throw new IllegalArgumentException("There is already a task with an ID of " + id + ".");
        }
        project.add(new Task(id, description));
    }

    public void check(TaskId id) {
        task(id).check();
    }

    public void uncheck(TaskId id) {
        task(id).uncheck();
    }

    public void schedule(TaskId id, Deadline deadline) {
        task(id).schedule(deadline);
    }

    public void delete(TaskId id) {
        projects.values().forEach(project -> project.delete(id));
    }

    public void showOn(TaskPresenter presenter) {
        projects.values().forEach(project -> project.showOn(presenter));
    }

    public void showDueOn(Day day, TaskPresenter presenter) {
        projects.values().forEach(project -> project.showDueOn(day, presenter));
    }

    private Task task(TaskId id) {
        return find(id).orElseThrow(() -> new NoSuchElementException("Unknown task " + id));
    }

    private Optional<Task> find(TaskId id) {
        return projects.values().stream()
                .map(project -> project.find(id))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .findFirst();
    }
}
