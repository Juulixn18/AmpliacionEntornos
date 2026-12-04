package com.codurance.training.tasks.domain;

import java.util.regex.Pattern;

/** Identificador de una tarea: solo letras ASCII y dígitos; distingue mayúsculas. */
public final class TaskId {
    private static final Pattern VALID = Pattern.compile("[A-Za-z0-9]+");

    private final String value;

    public TaskId(String value) {
        if (!VALID.matcher(value).matches()) {
            throw new IllegalArgumentException("\"" + value + "\" is not a valid ID. Use only letters and digits.");
        }
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TaskId && value.equals(((TaskId) other).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
