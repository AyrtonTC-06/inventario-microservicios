package com.ayrton.inventario.movimiento.client;

import com.ayrton.inventario.movimiento.client.dto.ProductoDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "producto-service")
public interface ProductoClient {

    @GetMapping("/api/productos/{id}")
    ProductoDto obtenerPorId(@PathVariable("id") Long id);
}
