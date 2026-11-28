package com.reservation.exception;

public class TableNumberAlreadyExistsException extends RuntimeException {

    public TableNumberAlreadyExistsException(int number) {
        super("Ya existe una mesa con el número " + number);
    }
}
