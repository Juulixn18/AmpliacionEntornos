package com.codurance.training.tasks.domain;

/** Identificador de una tarea. */
public final class TaskId {
    private final long value;

    public TaskId(String value) {
        this.value = Long.parseLong(value);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TaskId && value == ((TaskId) other).value;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(value);
    }

    @Override
    public String toString() {
        return Long.toString(value);
    }
}
