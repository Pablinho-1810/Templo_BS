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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;


import com.templo.templo_BS.model.Categoria;
import com.templo.templo_BS.repository.CategoriaRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaRepository repositorio;

    public CategoriaController(CategoriaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping
    public List<Categoria> listar() {
        return repositorio.listar();
    }

    @GetMapping("/{id}")
    public Categoria obtener(@PathVariable int id) {
        return repositorio.buscarPorId(id).orElseThrow(() -> noEncontrada(id));
    }

    @PostMapping
    public ResponseEntity<Categoria> crear(@Valid @RequestBody Categoria entrada) {
        Categoria creada = repositorio.crear(entrada);
        return ResponseEntity
                .created(URI.create("/api/categorias/" + creada.idCategoria()))
                .body(creada);
    }

    @PutMapping("/{id}")
    public Categoria actualizar(@PathVariable int id, @Valid @RequestBody Categoria entrada) {
        if (repositorio.actualizar(id, entrada) == 0) {
            throw noEncontrada(id);
        }
        return repositorio.buscarPorId(id).orElseThrow(() -> noEncontrada(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        if (repositorio.eliminar(id) == 0) {
            throw noEncontrada(id);
        }
        return ResponseEntity.noContent().build();
    }

    private ResponseStatusException noEncontrada(int id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la categoría con id " + id);
    }
}
