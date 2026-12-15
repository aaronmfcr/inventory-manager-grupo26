package com.inventario.dto;

import java.math.BigDecimal;

/**
 * Objetos que devuelve la API REST de estadísticas (se convierten a JSON).
 * Se usan "records" de Java: clases inmutables que solo transportan datos.
 */
public final class Estadisticas {

    private Estadisticas() {
    }

    /* Ingresos y unidades vendidas en un mes (gráfico de ventas mensuales) */
    public record VentaMensual(int anio, int mes, BigDecimal ingresos, long unidades) {
    }

    /* Stock total y cantidad de productos por categoría */
    public record StockCategoria(String categoria, long stock, long productos) {
    }

    /* Cantidad de productos en cada estado de stock */
    public record EstadoStock(long enStock, long stockBajo, long sinStock) {
    }

    /* Productos más vendidos */
    public record ProductoVendido(String producto, long unidades, BigDecimal ingresos) {
    }

    /* Resumen general para la página de inicio */
    public record Resumen(long productos, long ventas, BigDecimal ingresos, BigDecimal valorInventario) {
    }
}
