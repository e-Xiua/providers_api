package com.iwellness.providers.Servicio;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.iwellness.providers.Entidad.Reserva;
import com.iwellness.providers.Repositorio.IReservaRepositorio;
import com.iwellness.providers.Servicio.Reserva.IReservaServicioImpl;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas de IReservaServicioImpl")
public class IReservaServicioImplTest {

    @InjectMocks
    private IReservaServicioImpl reservaServicio;

    @Mock
    private IReservaRepositorio reservaRepositorio;

    private Reserva reserva;

    @BeforeEach
    void setUp() {
        reserva = new Reserva();
        reserva.setId(1L);
        reserva.set_idServicio(10L);
        reserva.set_idTurista(5L);
        reserva.setFechaReserva("2024-12-01");
        reserva.setFechaServicio("2024-12-02");
        reserva.setEstado("Pendiente");
    }

    @Test
    @DisplayName("BuscarTodos - Debería retornar lista de reservas")
    void testBuscarTodos_Success() {
        // Arrange
        List<Reserva> reservas = Arrays.asList(reserva, new Reserva());
        when(reservaRepositorio.findAll()).thenReturn(reservas);

        // Act
        List<Reserva> result = reservaServicio.BuscarTodos();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(reservaRepositorio).findAll();
    }

    @Test
    @DisplayName("BuscarTodos - Debería retornar lista vacía si no hay reservas")
    void testBuscarTodos_Empty() {
        // Arrange
        when(reservaRepositorio.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<Reserva> result = reservaServicio.BuscarTodos();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(reservaRepositorio).findAll();
    }

    @Test
    @DisplayName("BuscarPorId - Debería retornar reserva existente")
    void testBuscarPorId_Success() {
        // Arrange
        when(reservaRepositorio.findById(1L)).thenReturn(Optional.of(reserva));

        // Act
        Reserva result = reservaServicio.BuscarPorId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(10L, result.get_idServicio());
        assertEquals(5L, result.get_idTurista());
        verify(reservaRepositorio).findById(1L);
    }

    @Test
    @DisplayName("BuscarPorId - Debería lanzar excepción si no existe")
    void testBuscarPorId_NotFound() {
        // Arrange
        when(reservaRepositorio.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NoSuchElementException.class, () -> {
            reservaServicio.BuscarPorId(99L);
        });
        verify(reservaRepositorio).findById(99L);
    }

    @Test
    @DisplayName("Guardar - Debería guardar reserva correctamente")
    void testGuardar_Success() {
        // Arrange
        when(reservaRepositorio.save(reserva)).thenReturn(reserva);

        // Act
        Reserva result = reservaServicio.Guardar(reserva);

        // Assert
        assertNotNull(result);
        assertEquals(reserva.getId(), result.getId());
        verify(reservaRepositorio).save(reserva);
    }

    @Test
    @DisplayName("Guardar - Debería guardar nueva reserva sin ID")
    void testGuardar_NewReserva() {
        // Arrange
        Reserva nuevaReserva = new Reserva();
        nuevaReserva.set_idServicio(20L);
        nuevaReserva.set_idTurista(3L);
        nuevaReserva.setEstado("Pendiente");

        Reserva reservaGuardada = new Reserva();
        reservaGuardada.setId(2L);
        reservaGuardada.set_idServicio(20L);
        reservaGuardada.set_idTurista(3L);
        reservaGuardada.setEstado("Pendiente");

        when(reservaRepositorio.save(nuevaReserva)).thenReturn(reservaGuardada);

        // Act
        Reserva result = reservaServicio.Guardar(nuevaReserva);

        // Assert
        assertNotNull(result);
        assertEquals(2L, result.getId());
        verify(reservaRepositorio).save(nuevaReserva);
    }

    @Test
    @DisplayName("Actualizar - Debería actualizar reserva existente")
    void testActualizar_Success() {
        // Arrange
        reserva.setEstado("Confirmada");
        when(reservaRepositorio.save(reserva)).thenReturn(reserva);

        // Act
        Reserva result = reservaServicio.Actualizar(reserva);

        // Assert
        assertNotNull(result);
        assertEquals("Confirmada", result.getEstado());
        verify(reservaRepositorio).save(reserva);
    }

    @Test
    @DisplayName("Actualizar - Debería permitir cambiar fecha de servicio")
    void testActualizar_CambiarFecha() {
        // Arrange
        String nuevaFecha = "2024-12-15";
        reserva.setFechaServicio(nuevaFecha);
        when(reservaRepositorio.save(reserva)).thenReturn(reserva);

        // Act
        Reserva result = reservaServicio.Actualizar(reserva);

        // Assert
        assertNotNull(result);
        assertEquals(nuevaFecha, result.getFechaServicio());
        verify(reservaRepositorio).save(reserva);
    }

    @Test
    @DisplayName("Eliminar - Debería eliminar reserva por ID")
    void testEliminar_Success() {
        // Arrange
        doNothing().when(reservaRepositorio).deleteById(1L);

        // Act
        reservaServicio.Eliminar(1L);

        // Assert
        verify(reservaRepositorio).deleteById(1L);
    }

    @Test
    @DisplayName("Eliminar - Debería manejar eliminación de reserva inexistente")
    void testEliminar_NonExistent() {
        // Arrange
        doNothing().when(reservaRepositorio).deleteById(99L);

        // Act
        reservaServicio.Eliminar(99L);

        // Assert
        verify(reservaRepositorio).deleteById(99L);
    }

    @Test
    @DisplayName("obtenerReservasPorTurista - Debería retornar reservas del turista")
    void testObtenerReservasPorTurista_Success() {
        // Arrange
        Reserva reserva2 = new Reserva();
        reserva2.setId(2L);
        reserva2.set_idTurista(5L);
        
        List<Reserva> reservas = Arrays.asList(reserva, reserva2);
        when(reservaRepositorio.findBy_idTurista(5L)).thenReturn(reservas);

        // Act
        List<Reserva> result = reservaServicio.obtenerReservasPorTurista(5L);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(r -> r.get_idTurista().equals(5L)));
        verify(reservaRepositorio).findBy_idTurista(5L);
    }

    @Test
    @DisplayName("obtenerReservasPorTurista - Debería retornar lista vacía si turista no tiene reservas")
    void testObtenerReservasPorTurista_Empty() {
        // Arrange
        when(reservaRepositorio.findBy_idTurista(99L)).thenReturn(Collections.emptyList());

        // Act
        List<Reserva> result = reservaServicio.obtenerReservasPorTurista(99L);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(reservaRepositorio).findBy_idTurista(99L);
    }

    @Test
    @DisplayName("BuscarPorId - Debería manejar diferentes estados de reserva")
    void testBuscarPorId_DiferentesEstados() {
        // Arrange
        reserva.setEstado("Completada");
        when(reservaRepositorio.findById(1L)).thenReturn(Optional.of(reserva));

        // Act
        Reserva result = reservaServicio.BuscarPorId(1L);

        // Assert
        assertEquals("Completada", result.getEstado());
    }

    @Test
    @DisplayName("Guardar - Debería manejar reserva con todos los campos")
    void testGuardar_CompleteReserva() {
        // Arrange
        Reserva reservaCompleta = new Reserva();
        reservaCompleta.setId(3L);
        reservaCompleta.set_idServicio(15L);
        reservaCompleta.set_idTurista(7L);
        reservaCompleta.setFechaReserva("2024-12-05");
        reservaCompleta.setFechaServicio("2024-12-06");
        reservaCompleta.setEstado("Confirmada");

        when(reservaRepositorio.save(reservaCompleta)).thenReturn(reservaCompleta);

        // Act
        Reserva result = reservaServicio.Guardar(reservaCompleta);

        // Assert
        assertNotNull(result);
        assertEquals(3L, result.getId());
        assertEquals(15L, result.get_idServicio());
        assertEquals(7L, result.get_idTurista());
        assertEquals("Confirmada", result.getEstado());
        verify(reservaRepositorio).save(reservaCompleta);
    }

    @Test
    @DisplayName("obtenerReservasPorTurista - Debería retornar múltiples reservas ordenadas")
    void testObtenerReservasPorTurista_Multiple() {
        // Arrange
        Reserva r1 = new Reserva();
        r1.setId(1L);
        r1.set_idTurista(5L);
        r1.setEstado("Pendiente");

        Reserva r2 = new Reserva();
        r2.setId(2L);
        r2.set_idTurista(5L);
        r2.setEstado("Confirmada");

        Reserva r3 = new Reserva();
        r3.setId(3L);
        r3.set_idTurista(5L);
        r3.setEstado("Completada");

        List<Reserva> reservas = Arrays.asList(r1, r2, r3);
        when(reservaRepositorio.findBy_idTurista(5L)).thenReturn(reservas);

        // Act
        List<Reserva> result = reservaServicio.obtenerReservasPorTurista(5L);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(reservaRepositorio).findBy_idTurista(5L);
    }
}
