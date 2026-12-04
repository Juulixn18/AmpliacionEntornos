package com.codurance.training.tasks.domain;

/**
 * Puerto de salida: el dominio narra lo que hay que mostrar y la infraestructura decide cómo.
 * Así las entidades no necesitan getters.
 */
public interface TaskPresenter {
    void startProject(ProjectName name);

    void pendingTask(TaskId id, TaskDescription description);

    void completedTask(TaskId id, TaskDescription description);

    void endGroup();
}
