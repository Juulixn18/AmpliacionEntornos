package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class Project {
    private final ProjectName name;
    private final List<Task> tasks = new ArrayList<>();

    Project(ProjectName name) {
        this.name = name;
    }

    void add(Task task) {
        tasks.add(task);
    }

    Optional<Task> find(TaskId id) {
        return tasks.stream().filter(task -> task.isIdentifiedBy(id)).findFirst();
    }

    void showOn(TaskPresenter presenter) {
        presenter.startProject(name);
        tasks.forEach(task -> task.showOn(presenter));
        presenter.endGroup();
    }
}
