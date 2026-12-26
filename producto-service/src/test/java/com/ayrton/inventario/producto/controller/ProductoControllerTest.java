package com.ayrton.inventario.producto.controller;

import com.ayrton.inventario.producto.dto.ProductoRequest;
import com.ayrton.inventario.producto.dto.ProductoResponse;
import com.ayrton.inventario.producto.exception.DuplicateResourceException;
import com.ayrton.inventario.producto.exception.ResourceNotFoundException;
import com.ayrton.inventario.producto.service.ProductoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductoController.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoService productoService;

    private static final String JSON_VALIDO = """
            {"sku":"BEB-001","nombre":"Coca Cola 500ml","precio":3.50,
             "unidadMedida":"UNIDAD","categoriaId":1}
            """;

    private ProductoResponse responseEjemplo() {
        return new ProductoResponse(10L, "BEB-001", "Coca Cola 500ml", null,
                new BigDecimal("3.50"), "UNIDAD", true, 1L, "Bebidas",
                LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    @DisplayName("POST válido → 201 con header Location y el producto en el body")
    void crear_datosValidos_devuelve201() throws Exception {
        when(productoService.crear(any(ProductoRequest.class))).thenReturn(responseEjemplo());

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/productos/10")))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.categoriaNombre").value("Bebidas"));
    }

    @Test
    @DisplayName("POST inválido → 400 con los errores por campo, sin llamar al service")
    void crear_datosInvalidos_devuelve400() throws Exception {
        String jsonInvalido = """
                {"sku":"","nombre":"Test","precio":-5,"unidadMedida":"UNIDAD","categoriaId":1}
                """;

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores.sku").exists())
                .andExpect(jsonPath("$.errores.precio").exists());

        verifyNoInteractions(productoService);
    }

    @Test
    @DisplayName("POST con SKU duplicado → 409")
    void crear_skuDuplicado_devuelve409() throws Exception {
        when(productoService.crear(any(ProductoRequest.class)))
                .thenThrow(new DuplicateResourceException("Ya existe un producto con SKU 'BEB-001'"));

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ya existe un producto con SKU 'BEB-001'"));
    }

    @Test
    @DisplayName("GET de un id inexistente → 404 en formato ProblemDetail")
    void obtenerPorId_inexistente_devuelve404() throws Exception {
        when(productoService.obtenerPorId(99L))
                .thenThrow(new ResourceNotFoundException("Producto", 99L));

        mockMvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Producto con id 99 no encontrado"));
    }

    @Test
    @DisplayName("DELETE → 204 y delega el borrado al service")
    void eliminar_devuelve204() throws Exception {
        mockMvc.perform(delete("/api/productos/10"))
                .andExpect(status().isNoContent());

        verify(productoService).eliminar(10L);
    }
}
