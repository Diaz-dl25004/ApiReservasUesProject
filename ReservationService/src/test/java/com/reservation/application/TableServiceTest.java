package com.reservation.application;

import com.reservation.application.dto.TableCommand;
import com.reservation.domain.model.RestaurantTable;
import com.reservation.domain.repository.ReservationRepository;
import com.reservation.domain.repository.TableRepository;
import com.reservation.exception.TableHasReservationsException;
import com.reservation.exception.TableNotFoundException;
import com.reservation.exception.TableNumberAlreadyExistsException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TableServiceTest {

    @Mock
    private TableRepository tables;

    @Mock
    private ReservationRepository reservations;

    @InjectMocks
    private TableService service;

    private RestaurantTable table(Long id, int number, int capacity) {
        RestaurantTable t = new RestaurantTable(number, capacity);
        ReflectionTestUtils.setField(t, "id", id);
        return t;
    }

    @Test
    void create_numeroLibre_guardaLaMesa() {
        when(tables.existsByNumber(5, null)).thenReturn(false);
        when(tables.save(any(RestaurantTable.class))).thenAnswer(inv -> inv.getArgument(0));

        RestaurantTable result = service.create(new TableCommand(5, 4));

        assertEquals(5, result.getNumber());
        assertEquals(4, result.getCapacity());
        verify(tables).save(any(RestaurantTable.class));
    }

    @Test
    void create_numeroRepetido_lanzaExcepcion() {
        when(tables.existsByNumber(5, null)).thenReturn(true);

        assertThrows(TableNumberAlreadyExistsException.class,
                () -> service.create(new TableCommand(5, 4)));
        verify(tables, never()).save(any());
    }

    @Test
    void update_datosValidos_actualizaLaMesa() {
        when(tables.findById(1L)).thenReturn(Optional.of(table(1L, 1, 2)));
        when(tables.existsByNumber(7, 1L)).thenReturn(false);
        when(tables.save(any(RestaurantTable.class))).thenAnswer(inv -> inv.getArgument(0));

        RestaurantTable result = service.update(1L, new TableCommand(7, 6));

        assertEquals(7, result.getNumber());
        assertEquals(6, result.getCapacity());
    }

    @Test
    void update_mesaInexistente_lanzaNotFound() {
        when(tables.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TableNotFoundException.class,
                () -> service.update(99L, new TableCommand(7, 6)));
    }

    @Test
    void update_numeroDeOtraMesa_lanzaExcepcion() {
        when(tables.findById(1L)).thenReturn(Optional.of(table(1L, 1, 2)));
        when(tables.existsByNumber(7, 1L)).thenReturn(true);

        assertThrows(TableNumberAlreadyExistsException.class,
                () -> service.update(1L, new TableCommand(7, 6)));
        verify(tables, never()).save(any());
    }

    @Test
    void delete_sinReservas_eliminaLaMesa() {
        when(tables.findById(1L)).thenReturn(Optional.of(table(1L, 1, 2)));
        when(reservations.existsByTableId(1L)).thenReturn(false);

        service.delete(1L);

        verify(tables).deleteById(1L);
    }

    @Test
    void delete_conReservas_lanzaExcepcionYNoElimina() {
        when(tables.findById(1L)).thenReturn(Optional.of(table(1L, 1, 2)));
        when(reservations.existsByTableId(1L)).thenReturn(true);

        assertThrows(TableHasReservationsException.class, () -> service.delete(1L));
        verify(tables, never()).deleteById(any());
    }
}
