package com.templo.templo_BS.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.templo.templo_BS.model.Producto;
import com.templo.templo_BS.repository.ConsultaRepository;

@RestController
@RequestMapping("/api/consultas")
public class ConsultaController {

    private final ConsultaRepository repositorio;

    public ConsultaController(ConsultaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping("/productos-sobre-el-promedio")
    public List<Producto> productosSobreElPromedio() {
        return repositorio.productosSobreElPromedio();
    }

    @GetMapping("/productos-sin-ventas")
    public List<Producto> productosSinVentas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "'desde' no puede ser posterior a 'hasta'");
        }
        return repositorio.productosSinVentas(desde, hasta);
    }
}