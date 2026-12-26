package com.ayrton.inventario.movimiento.client;

import com.ayrton.inventario.movimiento.client.dto.InventarioDto;
import com.ayrton.inventario.movimiento.client.dto.MovimientoStockRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "inventario-service")
public interface InventarioClient {

    @PostMapping("/api/inventario/producto/{productoId}/aumentar")
    InventarioDto aumentar(@PathVariable("productoId") Long productoId,
                           @RequestBody MovimientoStockRequest request);

    @PostMapping("/api/inventario/producto/{productoId}/disminuir")
    InventarioDto disminuir(@PathVariable("productoId") Long productoId,
                            @RequestBody MovimientoStockRequest request);
}
