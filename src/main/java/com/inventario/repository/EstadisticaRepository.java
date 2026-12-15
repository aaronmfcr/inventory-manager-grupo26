package com.inventario.repository;

import com.inventario.domain.Venta;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/**
 * Consultas de agregación (JPQL con GROUP BY, SUM y COUNT) para la API REST
 * de estadísticas y los gráficos de la página de inicio.
 */
public interface EstadisticaRepository extends Repository<Venta, Integer> {

    /* Ingresos y unidades por año/mes a partir de una fecha */
    @Query("SELECT YEAR(v.fecha), MONTH(v.fecha), SUM(v.total), SUM(v.cantidad) "
            + "FROM Venta v WHERE v.fecha >= :desde "
            + "GROUP BY YEAR(v.fecha), MONTH(v.fecha) "
            + "ORDER BY YEAR(v.fecha), MONTH(v.fecha)")
    List<Object[]> ventasPorMes(@Param("desde") LocalDateTime desde);

    /* Stock total y número de productos de cada categoría */
    @Query("SELECT c.descripcion, COALESCE(SUM(p.existencias), 0), COUNT(p) "
            + "FROM Categoria c LEFT JOIN c.productos p "
            + "GROUP BY c.idCategoria, c.descripcion ORDER BY c.descripcion")
    List<Object[]> stockPorCategoria();

    @Query("SELECT COUNT(p) FROM Producto p WHERE p.existencias = 0")
    long contarSinStock();

    @Query("SELECT COUNT(p) FROM Producto p WHERE p.existencias > 0 AND p.existencias <= p.stockMinimo")
    long contarStockBajo();

    @Query("SELECT COUNT(p) FROM Producto p WHERE p.existencias > p.stockMinimo")
    long contarEnStock();

    /* Productos más vendidos (por unidades) */
    @Query("SELECT v.producto.nombre, SUM(v.cantidad), SUM(v.total) FROM Venta v "
            + "GROUP BY v.producto.idProducto, v.producto.nombre ORDER BY SUM(v.cantidad) DESC")
    List<Object[]> productosMasVendidos();

    /* Reportes: ventas dentro de un rango de fechas */
    @Query("SELECT v FROM Venta v WHERE v.fecha >= :desde AND v.fecha < :hasta ORDER BY v.fecha DESC")
    List<Venta> ventasEntre(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    /* Reportes: productos más vendidos dentro de un rango de fechas */
    @Query("SELECT v.producto.nombre, SUM(v.cantidad), SUM(v.total) FROM Venta v "
            + "WHERE v.fecha >= :desde AND v.fecha < :hasta "
            + "GROUP BY v.producto.idProducto, v.producto.nombre ORDER BY SUM(v.total) DESC")
    List<Object[]> productosVendidosEntre(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    /* Valor del inventario: precio por existencias de todos los productos */
    @Query("SELECT COALESCE(SUM(p.precio * p.existencias), 0) FROM Producto p")
    BigDecimal valorInventario();
}
