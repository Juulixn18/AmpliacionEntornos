package com.codurance.training.tasks.domain;

/** Puerto: el dominio no lee el reloj del sistema. */
public interface Calendar {
    Day today();
}
