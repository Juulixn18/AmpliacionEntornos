package com.codurance.training.tasks.domain;

import java.util.Optional;

final class Task {
    private final TaskId id;
    private final TaskDescription description;
    private final Day createdOn;
    private boolean done = false;
    private Deadline deadline;

    Task(TaskId id, TaskDescription description, Day createdOn) {
        this.id = id;
        this.description = description;
        this.createdOn = createdOn;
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

    void schedule(Deadline newDeadline) {
        deadline = newDeadline;
    }

    boolean isPendingAndDueOn(Day day) {
        return !done && deadline != null && deadline.fallsOn(day);
    }

    Day creationDay() {
        return createdOn;
    }

    Optional<Deadline> deadline() {
        return Optional.ofNullable(deadline);
    }

    void showOn(TaskPresenter presenter) {
        if (done) {
            presenter.completedTask(id, description);
        } else {
            presenter.pendingTask(id, description);
        }
    }
}
