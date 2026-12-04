package com.codurance.training.tasks.domain;

/** Una forma de consultar las tareas. Añadir otra no modifica {@link Projects}. */
public interface TaskView {
    void show(Projects projects, TaskPresenter presenter);
}
