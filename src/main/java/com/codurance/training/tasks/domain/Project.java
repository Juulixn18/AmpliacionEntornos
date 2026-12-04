package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

final class Project {
    private final ProjectName name;
    private final List<Task> tasks = new ArrayList<>();

    Project(ProjectName name) {
        this.name = name;
    }

    void add(Task task) {
        tasks.add(task);
    }

    void delete(TaskId id) {
        tasks.removeIf(task -> task.isIdentifiedBy(id));
    }

    Optional<Task> find(TaskId id) {
        return tasks.stream().filter(task -> task.isIdentifiedBy(id)).findFirst();
    }

    void showOn(TaskPresenter presenter) {
        show(tasks, presenter);
    }

    /** Un proyecto sin tareas para ese día no se menciona. */
    void showDueOn(Day day, TaskPresenter presenter) {
        List<Task> due = tasks.stream().filter(task -> task.isPendingAndDueOn(day)).collect(Collectors.toList());
        if (!due.isEmpty()) {
            show(due, presenter);
        }
    }

    private void show(List<Task> selected, TaskPresenter presenter) {
        presenter.startProject(name);
        selected.forEach(task -> task.showOn(presenter));
        presenter.endGroup();
    }
}
