package com.codurance.training.tasks;

import com.codurance.training.tasks.console.CommandInterpreter;
import com.codurance.training.tasks.domain.Calendar;
import com.codurance.training.tasks.domain.Day;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.LocalDate;

/** Punto de entrada: monta la aplicación y ejecuta el bucle de lectura. */
public final class TaskList {
    private static final String QUIT = "quit";

    private final BufferedReader in;
    private final PrintWriter out;
    private final CommandInterpreter interpreter;

    public static void main(String[] args) throws Exception {
        new TaskList().run();
    }

    public TaskList() {
        this(() -> new Day(LocalDate.now()));
    }

    TaskList(Calendar calendar) {
        this.in = new BufferedReader(new InputStreamReader(System.in));
        this.out = new PrintWriter(System.out);
        this.interpreter = new CommandInterpreter(out, calendar);
    }

    public void run() {
        while (true) {
            out.print("> ");
            out.flush();
            String command;
            try {
                command = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (command.equals(QUIT)) {
                break;
            }
            interpreter.execute(command);
        }
    }
}
