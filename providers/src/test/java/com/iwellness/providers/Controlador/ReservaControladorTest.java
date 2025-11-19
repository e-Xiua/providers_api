package com.iwellness.providers.Controlador;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iwellness.providers.Clientes.TuristaFeignClient;
import com.iwellness.providers.DTO.ReservaAnalisisDTO;
import com.iwellness.providers.DTO.TuristaDTO;
import com.iwellness.providers.Entidad.Reserva;
import com.iwellness.providers.Servicio.Rabbit.MensajeServiceProviders;
import com.iwellness.providers.Servicio.Reserva.IReservaServicio;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@DisplayName("Pruebas de ReservaControlador")
public class ReservaControladorTest {

    private MockMvc mockMvc;

    @Mock
    private IReservaServicio reservaServicio;

    @Mock
    private TuristaFeignClient turistaClient;

    @Mock
    private MensajeServiceProviders mensajeService;

    @InjectMocks
    private ReservaControlador reservaControlador;

    private ObjectMapper objectMapper;
    private Reserva reserva;
    private TuristaDTO turistaDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(reservaControlador).build();
        objectMapper = new ObjectMapper();

        // Setup datos de prueba
        turistaDTO = new TuristaDTO();
        turistaDTO.setId(1L);

        reserva = new Reserva();
        reserva.setId(1L);
        reserva.set_idServicio(10L);
        reserva.set_idTurista(1L);
        reserva.setFechaReserva("2024-12-01");
        reserva.setFechaServicio("2024-12-02");
        reserva.setEstado("Pendiente");
    }

    @Test
    @DisplayName("BuscarTodos - Debería retornar lista de reservas")
    void testBuscarTodos_Success() throws Exception {
        // Arrange
        List<Reserva> reservas = Arrays.asList(reserva, new Reserva());
        when(reservaServicio.BuscarTodos()).thenReturn(reservas);

        // Act & Assert
        mockMvc.perform(get("/api/reserva/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(reservaServicio).BuscarTodos();
    }

    @Test
    @DisplayName("BuscarTodos - Debería retornar lista vacía si no hay reservas")
    void testBuscarTodos_Empty() throws Exception {
        // Arrange
        when(reservaServicio.BuscarTodos()).thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/api/reserva/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("BuscarPorId - Debería retornar reserva existente")
    void testBuscarPorId_Success() throws Exception {
        // Arrange
        when(reservaServicio.BuscarPorId(1L)).thenReturn(reserva);

        // Act & Assert
        mockMvc.perform(get("/api/reserva/search/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(reservaServicio).BuscarPorId(1L);
    }

    @Test
    @DisplayName("BuscarPorId - Debería retornar 404 si no existe")
    void testBuscarPorId_NotFound() throws Exception {
        // Arrange
        when(reservaServicio.BuscarPorId(99L))
                .thenThrow(new NoSuchElementException("Reserva no encontrada"));

        // Act & Assert
        mockMvc.perform(get("/api/reserva/search/{id}", 99L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("guardar - Debería guardar reserva correctamente")
    void testGuardar_Success() throws Exception {
        // Arrange
        when(turistaClient.obtenerTurista(anyLong())).thenReturn(turistaDTO);
        when(reservaServicio.Guardar(any(Reserva.class))).thenReturn(reserva);
        doNothing().when(mensajeService).enviarMensajeReserva(any(ReservaAnalisisDTO.class));

        String reservaJson = objectMapper.writeValueAsString(reserva);

        // Act & Assert
        mockMvc.perform(post("/api/reserva/save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(reservaJson))
                .andExpect(status().isOk());

        verify(turistaClient).obtenerTurista(1L);
        verify(reservaServicio).Guardar(any(Reserva.class));
        verify(mensajeService).enviarMensajeReserva(any(ReservaAnalisisDTO.class));
    }

    @Test
    @DisplayName("guardar - Debería retornar error si turista no existe")
    void testGuardar_TuristaNotFound() throws Exception {
        // Arrange
        when(turistaClient.obtenerTurista(anyLong()))
                .thenThrow(new RuntimeException("Turista no encontrado"));

        String reservaJson = objectMapper.writeValueAsString(reserva);

        // Act & Assert
        mockMvc.perform(post("/api/reserva/save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(reservaJson))
                .andExpect(status().isBadRequest());

        verify(reservaServicio, never()).Guardar(any());
    }

    @Test
    @DisplayName("Actualizar - Debería actualizar reserva existente")
    void testActualizar_Success() throws Exception {
        // Arrange
        ReservaAnalisisDTO reservaDTO = new ReservaAnalisisDTO();
        reservaDTO.setId(1L);
        reservaDTO.set_idServicio(10L);
        reservaDTO.set_idTurista(1L);
        reservaDTO.setEstado("Confirmada");

        when(reservaServicio.BuscarPorId(1L)).thenReturn(reserva);
        when(turistaClient.obtenerTurista(1L)).thenReturn(turistaDTO);
        when(reservaServicio.Actualizar(any(Reserva.class))).thenReturn(reserva);
        doNothing().when(mensajeService).enviarMensajeReserva(any(ReservaAnalisisDTO.class));

        String reservaDTOJson = objectMapper.writeValueAsString(reservaDTO);

        // Act & Assert
        mockMvc.perform(put("/api/reserva/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(reservaDTOJson))
                .andExpect(status().isOk());

        verify(reservaServicio).BuscarPorId(1L);
        verify(reservaServicio).Actualizar(any(Reserva.class));
    }

    @Test
    @DisplayName("Actualizar - Debería retornar 404 si reserva no existe")
    void testActualizar_NotFound() throws Exception {
        // Arrange
        ReservaAnalisisDTO reservaDTO = new ReservaAnalisisDTO();
        reservaDTO.setId(99L);

        when(reservaServicio.BuscarPorId(99L))
                .thenThrow(new NoSuchElementException("Reserva no encontrada"));

        String reservaDTOJson = objectMapper.writeValueAsString(reservaDTO);

        // Act & Assert
        mockMvc.perform(put("/api/reserva/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(reservaDTOJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Eliminar - Debería eliminar reserva correctamente")
    void testEliminar_Success() throws Exception {
        // Arrange
        doNothing().when(reservaServicio).Eliminar(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/reserva/delete/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(reservaServicio).Eliminar(1L);
    }

    @Test
    @DisplayName("Eliminar - Debería retornar 404 si reserva no existe")
    void testEliminar_NotFound() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Reserva no encontrada"))
                .when(reservaServicio).Eliminar(99L);

        // Act & Assert
        mockMvc.perform(delete("/api/reserva/delete/{id}", 99L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("reservasPorTurista - Debería retornar reservas del turista")
    void testReservasPorTurista_Success() throws Exception {
        // Arrange
        List<Reserva> reservas = Arrays.asList(reserva);
        when(reservaServicio.obtenerReservasPorTurista(1L)).thenReturn(reservas);

        // Act & Assert
        mockMvc.perform(get("/api/reserva/reservasTurista/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(reservaServicio).obtenerReservasPorTurista(1L);
    }

    @Test
    @DisplayName("reservasPorTurista - Debería retornar lista vacía si turista no tiene reservas")
    void testReservasPorTurista_Empty() throws Exception {
        // Arrange
        when(reservaServicio.obtenerReservasPorTurista(1L)).thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/api/reserva/reservasTurista/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("guardar - Debería enviar mensaje a RabbitMQ")
    void testGuardar_EnviaMensajeRabbitMQ() throws Exception {
        // Arrange
        when(turistaClient.obtenerTurista(anyLong())).thenReturn(turistaDTO);
        when(reservaServicio.Guardar(any(Reserva.class))).thenReturn(reserva);
        doNothing().when(mensajeService).enviarMensajeReserva(any(ReservaAnalisisDTO.class));

        String reservaJson = objectMapper.writeValueAsString(reserva);

        // Act
        mockMvc.perform(post("/api/reserva/save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(reservaJson))
                .andExpect(status().isOk());

        // Assert
        verify(mensajeService).enviarMensajeReserva(any(ReservaAnalisisDTO.class));
    }

    @Test
    @DisplayName("Actualizar - Debería enviar mensaje a RabbitMQ")
    void testActualizar_EnviaMensajeRabbitMQ() throws Exception {
        // Arrange
        ReservaAnalisisDTO reservaDTO = new ReservaAnalisisDTO();
        reservaDTO.setId(1L);
        reservaDTO.set_idTurista(1L);

        when(reservaServicio.BuscarPorId(1L)).thenReturn(reserva);
        when(turistaClient.obtenerTurista(1L)).thenReturn(turistaDTO);
        when(reservaServicio.Actualizar(any(Reserva.class))).thenReturn(reserva);
        doNothing().when(mensajeService).enviarMensajeReserva(any(ReservaAnalisisDTO.class));

        String reservaDTOJson = objectMapper.writeValueAsString(reservaDTO);

        // Act
        mockMvc.perform(put("/api/reserva/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(reservaDTOJson))
                .andExpect(status().isOk());

        // Assert
        verify(mensajeService).enviarMensajeReserva(any(ReservaAnalisisDTO.class));
    }
}
