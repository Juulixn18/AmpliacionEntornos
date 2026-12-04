package com.codurance.training.tasks.domain;

import java.util.Optional;
import java.util.function.Predicate;

final class Project {
    private final ProjectName name;
    private final Tasks tasks = new Tasks();

    Project(ProjectName name) {
        this.name = name;
    }

    void add(Task task) {
        tasks.add(task);
    }

    void delete(TaskId id) {
        tasks.delete(id);
    }

    void addTasksTo(Tasks target) {
        target.addAll(tasks);
    }

    Optional<Task> find(TaskId id) {
        return tasks.find(id);
    }

    void showOn(TaskPresenter presenter) {
        show(tasks, presenter);
    }

    /** Un proyecto sin tareas que cumplan el criterio no se menciona. */
    void showMatching(Predicate<Task> criterion, TaskPresenter presenter) {
        Tasks selected = tasks.matching(criterion);
        if (!selected.isEmpty()) {
            show(selected, presenter);
        }
    }

    private void show(Tasks selected, TaskPresenter presenter) {
        presenter.startProject(name);
        selected.showOn(presenter);
        presenter.endGroup();
    }
}
