package com.codurance.training.tasks.domain;

public final class ProjectName {
    private final String name;

    public ProjectName(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ProjectName && name.equals(((ProjectName) other).name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return name;
    }
}
