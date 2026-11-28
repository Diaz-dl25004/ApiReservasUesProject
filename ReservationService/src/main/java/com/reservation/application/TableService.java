package com.reservation.application;

import com.reservation.application.dto.TableCommand;
import com.reservation.domain.model.RestaurantTable;
import com.reservation.domain.repository.ReservationRepository;
import com.reservation.domain.repository.TableRepository;
import com.reservation.exception.TableHasReservationsException;
import com.reservation.exception.TableNotFoundException;
import com.reservation.exception.TableNumberAlreadyExistsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TableService {

    private final TableRepository tables;
    private final ReservationRepository reservations;

    public TableService(TableRepository tables, ReservationRepository reservations) {
        this.tables = tables;
        this.reservations = reservations;
    }

    public List<RestaurantTable> list() {
        return tables.findAll();
    }

    public RestaurantTable get(Long id) {
        return tables.findById(id).orElseThrow(() -> new TableNotFoundException(id));
    }

    @Transactional
    public RestaurantTable create(TableCommand cmd) {
        if (tables.existsByNumber(cmd.number(), null)) {
            throw new TableNumberAlreadyExistsException(cmd.number());
        }
        return tables.save(new RestaurantTable(cmd.number(), cmd.capacity()));
    }

    @Transactional
    public RestaurantTable update(Long id, TableCommand cmd) {
        RestaurantTable table = get(id);
        if (tables.existsByNumber(cmd.number(), id)) {
            throw new TableNumberAlreadyExistsException(cmd.number());
        }
        table.update(cmd.number(), cmd.capacity());
        return tables.save(table);
    }

    @Transactional
    public void delete(Long id) {
        get(id);
        if (reservations.existsByTableId(id)) {
            throw new TableHasReservationsException(id);
        }
        tables.deleteById(id);
    }
}
