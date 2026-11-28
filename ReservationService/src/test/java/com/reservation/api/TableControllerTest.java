package com.reservation.api;

import com.reservation.application.TableService;
import com.reservation.application.dto.TableCommand;
import com.reservation.domain.model.RestaurantTable;
import com.reservation.exception.TableHasReservationsException;
import com.reservation.exception.TableNotFoundException;
import com.reservation.exception.TableNumberAlreadyExistsException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TableController.class)
class TableControllerTest {

    private static final String BODY_VALIDO = "{\"number\":1,\"capacity\":4}";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TableService service;

    private RestaurantTable table() {
        RestaurantTable t = new RestaurantTable(1, 4);
        ReflectionTestUtils.setField(t, "id", 10L);
        return t;
    }

    @Test
    void list_devuelve200ConLasMesas() throws Exception {
        when(service.list()).thenReturn(List.of(table()));

        mvc.perform(get("/api/tables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].number").value(1))
                .andExpect(jsonPath("$[0].capacity").value(4));
    }

    @Test
    void get_mesaExistente_devuelve200() throws Exception {
        when(service.get(10L)).thenReturn(table());

        mvc.perform(get("/api/tables/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void get_mesaInexistente_devuelve404() throws Exception {
        when(service.get(99L)).thenThrow(new TableNotFoundException(99L));

        mvc.perform(get("/api/tables/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_datosValidos_devuelve201() throws Exception {
        when(service.create(any(TableCommand.class))).thenReturn(table());

        mvc.perform(post("/api/tables")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void create_datosInvalidos_devuelve400() throws Exception {
        mvc.perform(post("/api/tables")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"number\":0,\"capacity\":4}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_numeroRepetido_devuelve409() throws Exception {
        when(service.create(any(TableCommand.class)))
                .thenThrow(new TableNumberAlreadyExistsException(1));

        mvc.perform(post("/api/tables")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY_VALIDO))
                .andExpect(status().isConflict());
    }

    @Test
    void update_datosValidos_devuelve200() throws Exception {
        when(service.update(eq(10L), any(TableCommand.class))).thenReturn(table());

        mvc.perform(put("/api/tables/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.capacity").value(4));
    }

    @Test
    void update_mesaInexistente_devuelve404() throws Exception {
        when(service.update(eq(99L), any(TableCommand.class)))
                .thenThrow(new TableNotFoundException(99L));

        mvc.perform(put("/api/tables/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY_VALIDO))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_mesaSinReservas_devuelve204() throws Exception {
        mvc.perform(delete("/api/tables/10"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_mesaConReservas_devuelve409() throws Exception {
        doThrow(new TableHasReservationsException(10L)).when(service).delete(10L);

        mvc.perform(delete("/api/tables/10"))
                .andExpect(status().isConflict());
    }
}
