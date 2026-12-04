package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;

/** Doble de prueba: anota lo que el dominio pide mostrar. */
final class RecordingPresenter implements TaskPresenter {
    final List<String> events = new ArrayList<>();

    @Override
    public void startProject(ProjectName name) {
        events.add("project " + name);
    }

    @Override
    public void startCreationDay(Day day) {
        events.add("created " + day);
    }

    @Override
    public void startDeadline(Deadline deadline) {
        events.add("deadline " + deadline);
    }

    @Override
    public void startWithoutDeadline() {
        events.add("no deadline");
    }

    @Override
    public void pendingTask(TaskId id, TaskDescription description) {
        events.add("pending " + id + " " + description);
    }

    @Override
    public void completedTask(TaskId id, TaskDescription description) {
        events.add("completed " + id + " " + description);
    }

    @Override
    public void endGroup() {
        events.add("end");
    }
}
