package com.templo.templo_BS.controller;

import com.templo.templo_BS.model.Analisis;
import com.templo.templo_BS.repository.AnalisisRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analisis")
public class AnalisisController {

    private final AnalisisRepository repo;

    public AnalisisController(AnalisisRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/ventas-por-dia")
    public List<Analisis.VentaDia> ventasPorDia() {
        return repo.ventasPorDia();
    }

    @GetMapping("/ventas-por-hora")
    public List<Analisis.VentaHora> ventasPorHora() {
        return repo.ventasPorHora();
    }

    @GetMapping("/top-productos")
    public List<Analisis.ProductoTop> topProductos(
            @RequestParam(defaultValue = "10") int limite) {
        return repo.topProductos(Math.max(1, Math.min(limite, 100)));
    }

    @GetMapping("/pares-categorias")
    public List<Analisis.ParCategorias> paresCategorias(
            @RequestParam(defaultValue = "10") int limite) {
        return repo.paresCategorias(Math.max(1, Math.min(limite, 100)));
    }

    @GetMapping("/lineas-promedio/por-dia")
    public List<Analisis.LineasPorDia> lineasPorDia() {
        return repo.lineasPromedioPorDia();
    }

    @GetMapping("/lineas-promedio/por-mesa")
    public List<Analisis.LineasPorMesa> lineasPorMesa() {
        return repo.lineasPromedioPorMesa();
    }
}