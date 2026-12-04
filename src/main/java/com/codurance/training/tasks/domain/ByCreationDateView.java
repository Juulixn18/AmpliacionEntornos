package com.codurance.training.tasks.domain;

/** Tareas agrupadas por día de creación, del más antiguo al más reciente. */
public final class ByCreationDateView implements TaskView {
    @Override
    public void show(Projects projects, TaskPresenter presenter) {
        projects.allTasks().forEachGroup(Task::creationDay, (day, tasks) -> {
            presenter.startCreationDay(day);
            tasks.showOn(presenter);
            presenter.endGroup();
        });
    }
}
