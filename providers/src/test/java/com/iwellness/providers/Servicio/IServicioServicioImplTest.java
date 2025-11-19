package com.iwellness.providers.Servicio;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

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
import org.springframework.web.server.ResponseStatusException;

import com.iwellness.providers.Clientes.PreferenciaFeignClient;
import com.iwellness.providers.Clientes.ProveedorFeignClient;
import com.iwellness.providers.DTO.ProveedorDTO;
import com.iwellness.providers.Entidad.Servicio;
import com.iwellness.providers.Repositorio.IServicioRepositorio;
import com.iwellness.providers.Servicio.Servicio.IServicioServicioImpl;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas de IServicioServicioImpl")
public class IServicioServicioImplTest {

    @InjectMocks
    private IServicioServicioImpl servicioServicio;

    @Mock
    private IServicioRepositorio servicioRepositorio;

    @Mock
    private ProveedorFeignClient proveedorFeignClient;

    @Mock
    private PreferenciaFeignClient preferenciaFeignClient;

    private Servicio servicio;
    private ProveedorDTO proveedorDTO;

    @BeforeEach
    void setUp() {
        servicio = new Servicio();
        servicio.set_idServicio(1L);
        servicio.set_idProveedor(10L);
        servicio.setNombre("Tour Volcán Arenal");
        servicio.setDescripcion("Tour guiado al volcán");
        servicio.setPrecio(50.0);

        proveedorDTO = new ProveedorDTO();
        proveedorDTO.setId(1L);
        ProveedorDTO.ProveedorInfo proveedorInfo = proveedorDTO.new ProveedorInfo();
        proveedorInfo.setNombreEmpresa("Proveedor Test");
        proveedorDTO.setProveedorInfo(proveedorInfo);
    }

    @Test
    @DisplayName("BuscarTodos - Debería retornar lista de servicios")
    public void testBuscarTodos() {
        // Arrange
        List<Servicio> servicios = Arrays.asList(servicio, new Servicio());
        when(servicioRepositorio.findAll()).thenReturn(servicios);

        // Act
        List<Servicio> result = servicioServicio.BuscarTodos();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(servicioRepositorio).findAll();
    }

    @Test
    @DisplayName("BuscarTodos - Debería retornar lista vacía si no hay servicios")
    public void testBuscarTodos_Empty() {
        // Arrange
        when(servicioRepositorio.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<Servicio> result = servicioServicio.BuscarTodos();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("BuscarPorId - Debería retornar servicio existente")
    public void testBuscarPorId() {
        // Arrange
        when(servicioRepositorio.findById(1L)).thenReturn(Optional.of(servicio));

        // Act
        Servicio result = servicioServicio.BuscarPorId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.get_idServicio());
        verify(servicioRepositorio).findById(1L);
    }

    @Test
    @DisplayName("BuscarPorId - Debería lanzar excepción si no existe")
    public void testBuscarPorId_NoExistente() {
        // Arrange
        when(servicioRepositorio.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NoSuchElementException.class, () -> {
            servicioServicio.BuscarPorId(99L);
        });
        verify(servicioRepositorio).findById(99L);
    }

    @Test
    @DisplayName("Guardar - Debería guardar servicio con proveedor válido")
    public void testGuardar() {
        // Arrange
        when(servicioRepositorio.save(servicio)).thenReturn(servicio);
        when(proveedorFeignClient.obtenerProveedor(10L)).thenReturn(proveedorDTO);

        // Act
        Servicio result = servicioServicio.Guardar(servicio);

        // Assert
        assertNotNull(result);
        verify(servicioRepositorio).save(servicio);
        verify(proveedorFeignClient).obtenerProveedor(10L);
    }

    @Test
    @DisplayName("Guardar - Debería lanzar excepción si proveedor no existe")
    public void testGuardar_ProveedorNoExiste() {
        // Arrange
        when(proveedorFeignClient.obtenerProveedor(10L)).thenReturn(null);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            servicioServicio.Guardar(servicio);
        });
    }

    @Test
    @DisplayName("Guardar - Debería lanzar excepción si falla comunicación con microservicio")
    public void testGuardar_ErrorComunicacion() {
        // Arrange
        when(proveedorFeignClient.obtenerProveedor(10L))
                .thenThrow(new RuntimeException("Error de conexión"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            servicioServicio.Guardar(servicio);
        });
    }

    @Test
    @DisplayName("Actualizar - Debería actualizar servicio correctamente")
    public void testActualizar() {
        // Arrange
        servicio.setPrecio(75.0);
        when(servicioRepositorio.save(servicio)).thenReturn(servicio);

        // Act
        Servicio result = servicioServicio.Actualizar(servicio);

        // Assert
        assertNotNull(result);
        assertEquals(75.0, result.getPrecio());
        verify(servicioRepositorio).save(servicio);
    }

    @Test
    @DisplayName("Eliminar - Debería eliminar servicio y sus preferencias")
    public void testEliminar() {
        // Arrange
        Long id = 1L;
        doNothing().when(preferenciaFeignClient).elimintarPreferenciasPorServicio(id);
        doNothing().when(servicioRepositorio).deleteById(id);

        // Act
        servicioServicio.Eliminar(id);

        // Assert
        verify(servicioRepositorio).deleteById(id);
        verify(preferenciaFeignClient).elimintarPreferenciasPorServicio(id);
    }

    @Test
    @DisplayName("obtenerServiciosPorProveedor - Debería retornar servicios del proveedor")
    public void testObtenerServiciosPorProveedor_Success() {
        // Arrange
        List<Servicio> servicios = Arrays.asList(servicio);
        when(servicioRepositorio.existsBy_idProveedor(10L)).thenReturn(true);
        when(servicioRepositorio.findBy_idProveedor(10L)).thenReturn(servicios);

        // Act
        List<Servicio> result = servicioServicio.obtenerServiciosPorProveedor(10L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(servicioRepositorio).findBy_idProveedor(10L);
    }

    @Test
    @DisplayName("obtenerServiciosPorProveedor - Debería lanzar excepción si proveedor no existe")
    public void testObtenerServiciosPorProveedor_ProveedorNoExiste() {
        // Arrange
        when(servicioRepositorio.existsBy_idProveedor(99L)).thenReturn(false);

        // Act & Assert
        assertThrows(ResponseStatusException.class, () -> {
            servicioServicio.obtenerServiciosPorProveedor(99L);
        });
    }

    @Test
    @DisplayName("eliminarServiciosPorProveedor - Debería eliminar todos los servicios del proveedor")
    public void testEliminarServiciosPorProveedor_Success() {
        // Arrange
        Servicio servicio2 = new Servicio();
        servicio2.set_idServicio(2L);
        servicio2.set_idProveedor(10L);

        List<Servicio> servicios = Arrays.asList(servicio, servicio2);
        when(servicioRepositorio.findBy_idProveedor(10L)).thenReturn(servicios);
        doNothing().when(preferenciaFeignClient).elimintarPreferenciasPorServicio(anyLong());
        doNothing().when(servicioRepositorio).deleteBy_idProveedor(10L);

        // Act
        servicioServicio.eliminarServiciosPorProveedor(10L);

        // Assert
        verify(preferenciaFeignClient, times(2)).elimintarPreferenciasPorServicio(anyLong());
        verify(servicioRepositorio).deleteBy_idProveedor(10L);
    }

    @Test
    @DisplayName("eliminarServiciosPorProveedor - Debería retornar silenciosamente si no hay servicios")
    public void testEliminarServiciosPorProveedor_SinServicios() {
        // Arrange
        when(servicioRepositorio.findBy_idProveedor(99L)).thenReturn(Collections.emptyList());

        // Act
        servicioServicio.eliminarServiciosPorProveedor(99L);

        // Assert
        verify(preferenciaFeignClient, never()).elimintarPreferenciasPorServicio(anyLong());
        verify(servicioRepositorio, never()).deleteBy_idProveedor(anyLong());
    }

    @Test
    @DisplayName("Guardar - Debería guardar servicio completo con todos los campos")
    public void testGuardar_ServicioCompleto() {
        // Arrange
        Servicio servicioCompleto = new Servicio();
        servicioCompleto.set_idServicio(5L);
        servicioCompleto.set_idProveedor(10L);
        servicioCompleto.setNombre("Tour completo");
        servicioCompleto.setDescripcion("Tour completo por la ciudad");
        servicioCompleto.setPrecio(150.0);
        servicioCompleto.setHorario("9:00-17:00");
        servicioCompleto.setTiempoAproximado(240);

        when(proveedorFeignClient.obtenerProveedor(10L)).thenReturn(proveedorDTO);
        when(servicioRepositorio.save(servicioCompleto)).thenReturn(servicioCompleto);

        // Act
        Servicio result = servicioServicio.Guardar(servicioCompleto);

        // Assert
        assertNotNull(result);
        assertEquals("Tour completo", result.getNombre());
        assertEquals(150.0, result.getPrecio());
        verify(servicioRepositorio).save(servicioCompleto);
    }
}