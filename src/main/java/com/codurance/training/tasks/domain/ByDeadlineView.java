package com.codurance.training.tasks.domain;

/** Tareas agrupadas por fecha límite, la más próxima primero; las que no tienen, al final. */
public final class ByDeadlineView implements TaskView {
    @Override
    public void show(Projects projects, TaskPresenter presenter) {
        Tasks all = projects.allTasks();
        all.matching(task -> task.deadline().isPresent())
                .forEachGroup(task -> task.deadline().get(), (deadline, tasks) -> {
                    presenter.startDeadline(deadline);
                    tasks.showOn(presenter);
                    presenter.endGroup();
                });
        Tasks unscheduled = all.matching(task -> !task.deadline().isPresent());
        if (!unscheduled.isEmpty()) {
            presenter.startWithoutDeadline();
            unscheduled.showOn(presenter);
            presenter.endGroup();
        }
    }
}
