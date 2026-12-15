package com.inventario.service;

import com.inventario.dto.Estadisticas.EstadoStock;
import com.inventario.dto.Estadisticas.ProductoVendido;
import com.inventario.dto.Estadisticas.Resumen;
import com.inventario.dto.Estadisticas.StockCategoria;
import com.inventario.dto.Estadisticas.VentaMensual;
import com.inventario.repository.EstadisticaRepository;
import com.inventario.repository.ProductoRepository;
import com.inventario.repository.VentaRepository;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/* Lógica de las estadísticas que alimentan los gráficos (investigación: API REST + Chart.js) */
@Service
public class EstadisticaService {

    private final EstadisticaRepository estadisticaRepository;
    private final ProductoRepository productoRepository;
    private final VentaRepository ventaRepository;

    public EstadisticaService(EstadisticaRepository estadisticaRepository,
            ProductoRepository productoRepository, VentaRepository ventaRepository) {
        this.estadisticaRepository = estadisticaRepository;
        this.productoRepository = productoRepository;
        this.ventaRepository = ventaRepository;
    }

    /* Ventas de los últimos "meses" meses; los meses sin ventas aparecen en cero */
    @Transactional(readOnly = true)
    public List<VentaMensual> getVentasMensuales(int meses) {
        int cantidad = Math.max(1, Math.min(meses, 24));
        YearMonth actual = YearMonth.now();
        YearMonth inicio = actual.minusMonths(cantidad - 1L);

        Map<YearMonth, Object[]> datos = new HashMap<>();
        for (Object[] fila : estadisticaRepository.ventasPorMes(inicio.atDay(1).atStartOfDay())) {
            datos.put(YearMonth.of(((Number) fila[0]).intValue(), ((Number) fila[1]).intValue()), fila);
        }

        List<VentaMensual> resultado = new ArrayList<>();
        for (YearMonth mes = inicio; !mes.isAfter(actual); mes = mes.plusMonths(1)) {
            Object[] fila = datos.get(mes);
            BigDecimal ingresos = fila == null ? BigDecimal.ZERO : (BigDecimal) fila[2];
            long unidades = fila == null ? 0 : ((Number) fila[3]).longValue();
            resultado.add(new VentaMensual(mes.getYear(), mes.getMonthValue(), ingresos, unidades));
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public List<StockCategoria> getStockPorCategoria() {
        return estadisticaRepository.stockPorCategoria().stream()
                .map(f -> new StockCategoria((String) f[0], ((Number) f[1]).longValue(), ((Number) f[2]).longValue()))
                .toList();
    }

    @Transactional(readOnly = true)
    public EstadoStock getEstadoStock() {
        return new EstadoStock(estadisticaRepository.contarEnStock(),
                estadisticaRepository.contarStockBajo(),
                estadisticaRepository.contarSinStock());
    }

    @Transactional(readOnly = true)
    public List<ProductoVendido> getProductosMasVendidos(int limite) {
        return estadisticaRepository.productosMasVendidos().stream()
                .limit(Math.max(1, Math.min(limite, 20)))
                .map(f -> new ProductoVendido((String) f[0], ((Number) f[1]).longValue(), (BigDecimal) f[2]))
                .toList();
    }

    @Transactional(readOnly = true)
    public Resumen getResumen() {
        BigDecimal ingresos = ventaRepository.totalIngresos();
        return new Resumen(productoRepository.count(), ventaRepository.count(),
                ingresos == null ? BigDecimal.ZERO : ingresos,
                estadisticaRepository.valorInventario());
    }
}
