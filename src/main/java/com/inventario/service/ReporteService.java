package com.inventario.service;

import com.inventario.domain.Producto;
import com.inventario.domain.Venta;
import com.inventario.dto.Estadisticas.ProductoVendido;
import com.inventario.repository.EstadisticaRepository;
import com.inventario.repository.ProductoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/* Reportes de ventas por rango de fechas y de inventario, con exportación a CSV (Excel) */
@Service
public class ReporteService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String SEPARADOR = ";";

    private final EstadisticaRepository estadisticaRepository;
    private final ProductoRepository productoRepository;

    public ReporteService(EstadisticaRepository estadisticaRepository, ProductoRepository productoRepository) {
        this.estadisticaRepository = estadisticaRepository;
        this.productoRepository = productoRepository;
    }

    /* Ventas entre dos fechas, ambas incluidas */
    @Transactional(readOnly = true)
    public List<Venta> getVentas(LocalDate desde, LocalDate hasta) {
        return estadisticaRepository.ventasEntre(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    @Transactional(readOnly = true)
    public List<ProductoVendido> getProductosVendidos(LocalDate desde, LocalDate hasta) {
        return estadisticaRepository.productosVendidosEntre(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay())
                .stream()
                .map(f -> new ProductoVendido((String) f[0], ((Number) f[1]).longValue(), (BigDecimal) f[2]))
                .toList();
    }

    public BigDecimal getTotalIngresos(List<Venta> ventas) {
        return ventas.stream().map(Venta::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long getTotalUnidades(List<Venta> ventas) {
        return ventas.stream().mapToLong(Venta::getCantidad).sum();
    }

    @Transactional(readOnly = true)
    public BigDecimal getValorInventario() {
        return estadisticaRepository.valorInventario();
    }

    /* CSV de ventas. Se usa ";" para que Excel en español separe las columnas */
    @Transactional(readOnly = true)
    public String csvVentas(LocalDate desde, LocalDate hasta) {
        var csv = new StringBuilder();
        linea(csv, "Fecha", "SKU", "Producto", "Categoría", "Cantidad", "Precio unitario", "Total");
        for (Venta v : getVentas(desde, hasta)) {
            Producto p = v.getProducto();
            linea(csv, v.getFecha().format(FECHA), p.getSku(), p.getNombre(),
                    p.getCategoria() == null ? "" : p.getCategoria().getDescripcion(),
                    String.valueOf(v.getCantidad()), numero(v.getPrecioUnitario()), numero(v.getTotal()));
        }
        return csv.toString();
    }

    /* CSV con el inventario actual y el valor de cada producto */
    @Transactional(readOnly = true)
    public String csvInventario() {
        var csv = new StringBuilder();
        linea(csv, "SKU", "Producto", "Categoría", "Precio", "Stock", "Stock mínimo", "Estado", "Valor en inventario");
        for (Producto p : productoRepository.findAllByOrderBySkuAsc()) {
            BigDecimal valor = p.getPrecio().multiply(BigDecimal.valueOf(p.getExistencias()));
            linea(csv, p.getSku(), p.getNombre(),
                    p.getCategoria() == null ? "" : p.getCategoria().getDescripcion(),
                    numero(p.getPrecio()), String.valueOf(p.getExistencias()), String.valueOf(p.getStockMinimo()),
                    estado(p.getEstadoStock()), numero(valor));
        }
        return csv.toString();
    }

    private static String estado(String estado) {
        return switch (estado) {
            case "SIN_STOCK" -> "Sin stock";
            case "STOCK_BAJO" -> "Stock bajo";
            default -> "En stock";
        };
    }

    private static String numero(BigDecimal valor) {
        return valor == null ? "0" : valor.stripTrailingZeros().toPlainString().replace('.', ',');
    }

    /* Agrega una fila al CSV escapando comillas y separadores */
    private static void linea(StringBuilder csv, String... columnas) {
        for (int i = 0; i < columnas.length; i++) {
            String valor = columnas[i] == null ? "" : columnas[i];
            if (valor.contains(SEPARADOR) || valor.contains("\"") || valor.contains("\n")) {
                valor = "\"" + valor.replace("\"", "\"\"") + "\"";
            }
            csv.append(valor);
            csv.append(i < columnas.length - 1 ? SEPARADOR : "\r\n");
        }
    }
}
