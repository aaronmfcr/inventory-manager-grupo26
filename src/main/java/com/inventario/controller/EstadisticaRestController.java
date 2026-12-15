package com.inventario.controller;

import com.inventario.dto.Estadisticas.EstadoStock;
import com.inventario.dto.Estadisticas.ProductoVendido;
import com.inventario.dto.Estadisticas.Resumen;
import com.inventario.dto.Estadisticas.StockCategoria;
import com.inventario.dto.Estadisticas.VentaMensual;
import com.inventario.service.EstadisticaService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Investigación (temática no vista en el curso): API REST.
 * A diferencia de los @Controller que devuelven vistas Thymeleaf, un @RestController
 * devuelve datos en formato JSON. La página de inicio los consume con fetch()
 * y los dibuja con la librería Chart.js.
 */
@RestController
@RequestMapping("/api/estadisticas")
public class EstadisticaRestController {

    private final EstadisticaService estadisticaService;

    public EstadisticaRestController(EstadisticaService estadisticaService) {
        this.estadisticaService = estadisticaService;
    }

    /* GET /api/estadisticas/resumen */
    @GetMapping("/resumen")
    public Resumen resumen() {
        return estadisticaService.getResumen();
    }

    /* GET /api/estadisticas/ventas-mensuales?meses=12 */
    @GetMapping("/ventas-mensuales")
    public List<VentaMensual> ventasMensuales(@RequestParam(defaultValue = "12") int meses) {
        return estadisticaService.getVentasMensuales(meses);
    }

    /* GET /api/estadisticas/stock-categorias */
    @GetMapping("/stock-categorias")
    public List<StockCategoria> stockPorCategoria() {
        return estadisticaService.getStockPorCategoria();
    }

    /* GET /api/estadisticas/estado-stock */
    @GetMapping("/estado-stock")
    public EstadoStock estadoStock() {
        return estadisticaService.getEstadoStock();
    }

    /* GET /api/estadisticas/mas-vendidos?limite=5 */
    @GetMapping("/mas-vendidos")
    public List<ProductoVendido> masVendidos(@RequestParam(defaultValue = "5") int limite) {
        return estadisticaService.getProductosMasVendidos(limite);
    }
}
