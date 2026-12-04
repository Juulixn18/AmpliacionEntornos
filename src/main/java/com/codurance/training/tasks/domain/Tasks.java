package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Colección propia de tareas, en orden de inserción. */
final class Tasks {
    private final List<Task> tasks = new ArrayList<>();

    void add(Task task) {
        tasks.add(task);
    }

    void delete(TaskId id) {
        tasks.removeIf(task -> task.isIdentifiedBy(id));
    }

    Optional<Task> find(TaskId id) {
        return tasks.stream().filter(task -> task.isIdentifiedBy(id)).findFirst();
    }

    Tasks matching(Predicate<Task> criterion) {
        Tasks selected = new Tasks();
        tasks.stream().filter(criterion).forEach(selected::add);
        return selected;
    }

    boolean isEmpty() {
        return tasks.isEmpty();
    }

    void showOn(TaskPresenter presenter) {
        tasks.forEach(task -> task.showOn(presenter));
    }
}
