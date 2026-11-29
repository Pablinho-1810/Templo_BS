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

import com.templo.templo_BS.model.Producto;
import com.templo.templo_BS.repository.ProductoRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoRepository repositorio;

    public ProductoController(ProductoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping
    public List<Producto> listar(@RequestParam(required = false) Integer categoria) {
        return repositorio.listar(categoria);
    }

    @GetMapping("/{id}")
    public Producto obtener(@PathVariable int id) {
        return repositorio.buscarPorId(id).orElseThrow(() -> noEncontrado(id));
    }

    @PostMapping
    public ResponseEntity<Producto> crear(@Valid @RequestBody Producto entrada) {
        Producto creado = repositorio.crear(entrada);
        return ResponseEntity.created(URI.create("/api/productos/" + creado.idProducto())).body(creado);
    }

    @PutMapping("/{id}")
    public Producto actualizar(@PathVariable int id, @Valid @RequestBody Producto entrada) {
        if (repositorio.actualizar(id, entrada) == 0) {
            throw noEncontrado(id);
        }
        return repositorio.buscarPorId(id).orElseThrow(() -> noEncontrado(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        if (repositorio.eliminar(id) == 0) {
            throw noEncontrado(id);
        }
        return ResponseEntity.noContent().build();
    }

    private ResponseStatusException noEncontrado(int id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el producto con id " + id);
    }
}
