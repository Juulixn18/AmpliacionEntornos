package com.codurance.training.tasks.domain;

/** Tareas pendientes cuya fecha límite es el día indicado. */
public final class DueOnView implements TaskView {
    private final Day day;

    public DueOnView(Day day) {
        this.day = day;
    }

    @Override
    public void show(Projects projects, TaskPresenter presenter) {
        projects.forEach(project -> project.showMatching(task -> task.isPendingAndDueOn(day), presenter));
    }
}
