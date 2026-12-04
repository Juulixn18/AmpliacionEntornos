package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;

/** Colección propia de tareas, en orden de inserción. */
final class Tasks {
    private final List<Task> tasks = new ArrayList<>();

    void add(Task task) {
        tasks.add(task);
    }

    void addAll(Tasks others) {
        tasks.addAll(others.tasks);
    }

    /** Agrupa por una clave, con los grupos en el orden natural de esta. */
    <K extends Comparable<K>> void forEachGroup(Function<Task, K> key, BiConsumer<K, Tasks> action) {
        Map<K, Tasks> groups = new TreeMap<>();
        tasks.forEach(task -> groups.computeIfAbsent(key.apply(task), unused -> new Tasks()).add(task));
        groups.forEach(action);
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
