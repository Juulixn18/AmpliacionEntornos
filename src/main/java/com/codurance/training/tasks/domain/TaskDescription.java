package com.codurance.training.tasks.domain;

public final class TaskDescription {
    private final String text;

    public TaskDescription(String text) {
        this.text = text;
    }

    @Override
    public String toString() {
        return text;
    }
}
