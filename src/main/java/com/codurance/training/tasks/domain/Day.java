package com.codurance.training.tasks.domain;

import java.time.LocalDate;

/** Un día del calendario. */
public final class Day implements Comparable<Day> {
    private final LocalDate date;

    public Day(LocalDate date) {
        this.date = date;
    }

    @Override
    public int compareTo(Day other) {
        return date.compareTo(other.date);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Day && date.equals(((Day) other).date);
    }

    @Override
    public int hashCode() {
        return date.hashCode();
    }

    @Override
    public String toString() {
        return date.format(Deadline.FORMAT);
    }
}
