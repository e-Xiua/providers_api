package com.iwellness.providers.Controlador;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iwellness.providers.Clientes.ProveedorFeignClient;
import com.iwellness.providers.DTO.ProveedorDTO;
import com.iwellness.providers.Entidad.Servicio;
import com.iwellness.providers.Servicio.Servicio.IServicioServicio;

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
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@DisplayName("Pruebas de ServicioControlador")
public class ServicioControladorTest {

    private MockMvc mockMvc;

    @Mock
    private IServicioServicio servicioServicio;

    @Mock
    private ProveedorFeignClient proveedorClient;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private ServicioControlador servicioControlador;

    private ObjectMapper objectMapper;
    private Servicio servicio;
    private ProveedorDTO proveedorDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(servicioControlador).build();
        objectMapper = new ObjectMapper();

        // Setup datos de prueba
        servicio = new Servicio();
        servicio.set_idServicio(1L);
        servicio.set_idProveedor(10L);
        servicio.setNombre("Tour Volcán");
        servicio.setDescripcion("Tour guiado");
        servicio.setPrecio(50.0);
        servicio.setEstado(true);

        // Setup ProveedorDTO con estructura anidada
        proveedorDTO = new ProveedorDTO();
        proveedorDTO.setId(100L);
        ProveedorDTO.ProveedorInfo proveedorInfo = proveedorDTO.new ProveedorInfo();
        proveedorInfo.setId(10L);
        proveedorInfo.setCoordenadaX("9.9324");
        proveedorInfo.setCoordenadaY("-84.0797");
        proveedorInfo.setNombreEmpresa("Proveedor Test");
        proveedorDTO.setProveedorInfo(proveedorInfo);
    }

    @Test
    @DisplayName("BuscarTodos - Debería retornar lista de servicios")
    public void testBuscarTodos_Success() throws Exception {
        // Arrange
        List<Servicio> servicios = Arrays.asList(servicio, new Servicio());
        when(servicioServicio.BuscarTodos()).thenReturn(servicios);

        // Act & Assert
        mockMvc.perform(get("/api/servicio/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(servicioServicio).BuscarTodos();
    }

    @Test
    @DisplayName("BuscarTodos - Debería retornar lista vacía si no hay servicios")
    public void testBuscarTodos_Empty() throws Exception {
        // Arrange
        when(servicioServicio.BuscarTodos()).thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/api/servicio/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("BuscarPorId - Debería retornar servicio existente")
    public void testBuscarPorId_Success() throws Exception {
        // Arrange
        when(servicioServicio.BuscarPorId(1L)).thenReturn(servicio);

        // Act & Assert
        mockMvc.perform(get("/api/servicio/search/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(servicioServicio).BuscarPorId(1L);
    }

    @Test
    @DisplayName("BuscarPorId - Debería retornar 404 si no existe")
    public void testBuscarPorId_NotFound() throws Exception {
        // Arrange
        when(servicioServicio.BuscarPorId(99L))
            .thenThrow(new NoSuchElementException("Servicio no encontrado"));

        // Act & Assert
        mockMvc.perform(get("/api/servicio/search/{id}", 99L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Guardar - Debería guardar servicio correctamente")
    public void testGuardar_Success() throws Exception {
        // Arrange
        when(servicioServicio.Guardar(any(Servicio.class))).thenReturn(servicio);
        when(proveedorClient.obtenerProveedor(anyLong())).thenReturn(proveedorDTO);
        doNothing().when(rabbitTemplate).convertAndSend(anyString(), anyString(), (Object) any());
        String servicioJson = objectMapper.writeValueAsString(servicio);

        // Act & Assert
        mockMvc.perform(post("/api/servicio/save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(servicioJson))
                .andExpect(status().isOk());

        verify(servicioServicio).Guardar(any(Servicio.class));
        verify(proveedorClient).obtenerProveedor(10L);
        verify(rabbitTemplate).convertAndSend(anyString(), anyString(), (Object) any());
    }

    @Test
    @DisplayName("Guardar - Debería retornar error si falla el guardado")
    public void testGuardar_BadRequest() throws Exception {
        // Arrange
        when(servicioServicio.Guardar(any(Servicio.class)))
            .thenThrow(new RuntimeException("Error al guardar"));

        String servicioJson = objectMapper.writeValueAsString(servicio);

        // Act & Assert
        mockMvc.perform(post("/api/servicio/save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(servicioJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Actualizar - Debería actualizar servicio correctamente")
    public void testActualizar_Success() throws Exception {
        // Arrange
        servicio.setPrecio(75.0);
        when(servicioServicio.Actualizar(any(Servicio.class))).thenReturn(servicio);
        when(proveedorClient.obtenerProveedor(anyLong())).thenReturn(proveedorDTO);
        doNothing().when(rabbitTemplate).convertAndSend(anyString(), anyString(), (Object) any());
        String servicioJson = objectMapper.writeValueAsString(servicio);

        // Act & Assert
        mockMvc.perform(put("/api/servicio/update/dummy")
                .contentType(MediaType.APPLICATION_JSON)
                .content(servicioJson))
                .andExpect(status().isOk());

        verify(servicioServicio, times(2)).Actualizar(any(Servicio.class));
        verify(proveedorClient).obtenerProveedor(10L);
        verify(rabbitTemplate).convertAndSend(anyString(), anyString(), (Object) any());
    }

    @Test
    @DisplayName("Actualizar - Debería retornar error si falla la actualización")
    public void testActualizar_BadRequest() throws Exception {
        // Arrange
        when(servicioServicio.Actualizar(any(Servicio.class)))
            .thenThrow(new RuntimeException("Error al actualizar"));

        String servicioJson = objectMapper.writeValueAsString(servicio);

        // Act & Assert
        mockMvc.perform(put("/api/servicio/update/dummy")
                .contentType(MediaType.APPLICATION_JSON)
                .content(servicioJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Eliminar - Debería eliminar servicio correctamente")
    public void testEliminar_Success() throws Exception {
        // Arrange
        doNothing().when(servicioServicio).Eliminar(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/servicio/delete/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(servicioServicio).Eliminar(1L);
    }

    @Test
    @DisplayName("Eliminar - Debería retornar 404 si no existe")
    public void testEliminar_NotFound() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Servicio no encontrado"))
            .when(servicioServicio).Eliminar(99L);

        // Act & Assert
        mockMvc.perform(delete("/api/servicio/delete/{id}", 99L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
