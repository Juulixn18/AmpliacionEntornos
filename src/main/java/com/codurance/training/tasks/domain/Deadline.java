package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Fecha límite de una tarea, escrita como dd-MM-yyyy. */
public final class Deadline implements Comparable<Deadline> {
    static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final LocalDate date;

    public Deadline(String text) {
        try {
            this.date = LocalDate.parse(text, FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("\"" + text + "\" is not a valid date. Use dd-MM-yyyy.", e);
        }
    }

    boolean fallsOn(Day day) {
        return day.equals(new Day(date));
    }

    @Override
    public int compareTo(Deadline other) {
        return date.compareTo(other.date);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Deadline && date.equals(((Deadline) other).date);
    }

    @Override
    public int hashCode() {
        return date.hashCode();
    }

    @Override
    public String toString() {
        return date.format(FORMAT);
    }
}
