package com.codurance.training.tasks.domain;

final class Task {
    private final TaskId id;
    private final TaskDescription description;
    private boolean done = false;

    Task(TaskId id, TaskDescription description) {
        this.id = id;
        this.description = description;
    }

    boolean isIdentifiedBy(TaskId other) {
        return id.equals(other);
    }

    void check() {
        done = true;
    }

    void uncheck() {
        done = false;
    }

    void showOn(TaskPresenter presenter) {
        if (done) {
            presenter.completedTask(id, description);
        } else {
            presenter.pendingTask(id, description);
        }
    }
}
