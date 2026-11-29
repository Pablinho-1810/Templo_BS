package com.templo.templo_BS.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.templo.templo_BS.model.ParProductos;
import com.templo.templo_BS.model.TotalFactura;
import com.templo.templo_BS.repository.VistaRepository;

@RestController
@RequestMapping("/api/vistas")
public class VistaController {

    private final VistaRepository repositorio;

    public VistaController(VistaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping("/total-factura")
    public List<TotalFactura> totalesFactura(@RequestParam(defaultValue = "100") int limite,
                                             @RequestParam(defaultValue = "0") int desplazamiento) {
        return repositorio.totalesFactura(Math.max(1, Math.min(limite, 500)), Math.max(0, desplazamiento));
    }

    @GetMapping("/total-factura/{id}")
    public TotalFactura totalDeFactura(@PathVariable int id) {
        return repositorio.totalDeFactura(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la factura con id " + id));
    }

    @GetMapping("/pares-productos")
    public List<ParProductos> paresProductos(@RequestParam(defaultValue = "10") int limite) {
        return repositorio.paresProductos(Math.max(1, Math.min(limite, 100)));
    }
}