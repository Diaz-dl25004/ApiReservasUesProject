package com.reservation.exception;

public class TableHasReservationsException extends RuntimeException {

    public TableHasReservationsException(Long id) {
        super("No se puede eliminar la mesa " + id + " porque tiene reservas");
    }
}
