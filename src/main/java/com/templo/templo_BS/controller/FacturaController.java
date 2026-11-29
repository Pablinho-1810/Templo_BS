package com.templo.templo_BS.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.templo.templo_BS.model.Factura;
import com.templo.templo_BS.repository.FacturaRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/facturas")
public class FacturaController {

    private final FacturaRepository repositorio;

    public FacturaController(FacturaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping
    public List<Factura> listar(@RequestParam(defaultValue = "100") int limite,
                                @RequestParam(defaultValue = "0") int desplazamiento) {
        int limiteSeguro = Math.max(1, Math.min(limite, 500));
        int desplazamientoSeguro = Math.max(0, desplazamiento);
        return repositorio.listar(limiteSeguro, desplazamientoSeguro);
    }

    @GetMapping("/{id}")
    public Factura obtener(@PathVariable int id) {
        return repositorio.buscarPorId(id).orElseThrow(() -> noEncontrada(id));
    }

    @PostMapping
    public ResponseEntity<Factura> crear(@Valid @RequestBody Factura entrada) {
        Factura creada = repositorio.crear(entrada);
        return ResponseEntity.created(URI.create("/api/facturas/" + creada.idFactura())).body(creada);
    }

    @PutMapping("/{id}")
    public Factura actualizar(@PathVariable int id, @Valid @RequestBody Factura entrada) {
        if (!repositorio.reemplazar(id, entrada)) {
            throw noEncontrada(id);
        }
        return repositorio.buscarPorId(id).orElseThrow(() -> noEncontrada(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        if (!repositorio.eliminar(id)) {
            throw noEncontrada(id);
        }
        return ResponseEntity.noContent().build();
    }

    private ResponseStatusException noEncontrada(int id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la factura con id " + id);
    }
}