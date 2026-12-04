package com.codurance.training.tasks.domain;

public final class ByProjectView implements TaskView {
    @Override
    public void show(Projects projects, TaskPresenter presenter) {
        projects.forEach(project -> project.showOn(presenter));
    }
}
