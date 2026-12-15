package com.inventario.controller;

import com.inventario.service.ReporteService;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/* Reportes de ventas por fechas e inventario, con descarga en CSV */
@Controller
@RequestMapping("/reporte")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    /* Por defecto muestra el mes actual */
    @GetMapping
    public String reporte(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            Model model) {
        LocalDate fin = hasta == null ? LocalDate.now() : hasta;
        LocalDate inicio = desde == null ? fin.withDayOfMonth(1) : desde;
        if (inicio.isAfter(fin)) {
            LocalDate temporal = inicio;
            inicio = fin;
            fin = temporal;
        }
        var ventas = reporteService.getVentas(inicio, fin);
        model.addAttribute("desde", inicio);
        model.addAttribute("hasta", fin);
        model.addAttribute("ventas", ventas);
        model.addAttribute("totalVentas", ventas.size());
        model.addAttribute("totalUnidades", reporteService.getTotalUnidades(ventas));
        model.addAttribute("totalIngresos", reporteService.getTotalIngresos(ventas));
        model.addAttribute("productosVendidos", reporteService.getProductosVendidos(inicio, fin));
        model.addAttribute("valorInventario", reporteService.getValorInventario());
        return "reporte/ventas";
    }

    @GetMapping("/ventas.csv")
    public ResponseEntity<byte[]> ventasCsv(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return archivoCsv(reporteService.csvVentas(desde, hasta), "ventas_" + desde + "_" + hasta + ".csv");
    }

    @GetMapping("/inventario.csv")
    public ResponseEntity<byte[]> inventarioCsv() {
        return archivoCsv(reporteService.csvInventario(), "inventario_" + LocalDate.now() + ".csv");
    }

    /* El BOM (﻿) hace que Excel reconozca las tildes en UTF-8 */
    private ResponseEntity<byte[]> archivoCsv(String contenido, String nombre) {
        byte[] bytes = ("﻿" + contenido).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombre + "\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(bytes);
    }
}
