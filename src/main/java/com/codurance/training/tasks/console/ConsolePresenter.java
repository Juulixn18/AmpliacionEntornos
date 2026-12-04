package com.codurance.training.tasks.console;

import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskDescription;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.TaskPresenter;

import java.io.PrintWriter;

final class ConsolePresenter implements TaskPresenter {
    private final PrintWriter out;

    ConsolePresenter(PrintWriter out) {
        this.out = out;
    }

    @Override
    public void startProject(ProjectName name) {
        out.println(name);
    }

    @Override
    public void pendingTask(TaskId id, TaskDescription description) {
        task(' ', id, description);
    }

    @Override
    public void completedTask(TaskId id, TaskDescription description) {
        task('x', id, description);
    }

    @Override
    public void endGroup() {
        out.println();
    }

    private void task(char mark, TaskId id, TaskDescription description) {
        out.printf("    [%c] %s: %s%n", mark, id, description);
    }
}
