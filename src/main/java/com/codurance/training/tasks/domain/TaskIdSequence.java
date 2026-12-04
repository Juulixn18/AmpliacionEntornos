package com.codurance.training.tasks.domain;

/** Secuencia de identificadores numéricos. Consultar y avanzar son operaciones distintas (CQS). */
final class TaskIdSequence {
    private long last = 0;

    TaskId next() {
        return new TaskId(Long.toString(last + 1));
    }

    void advance() {
        last++;
    }
}
