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

import com.templo.templo_BS.model.Usuario;
import com.templo.templo_BS.repository.UsuarioRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRepository repositorio;

    public UsuarioController(UsuarioRepository repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping
    public List<Usuario> listar() {
        return repositorio.listar();
    }

    @GetMapping("/{id}")
    public Usuario obtener(@PathVariable int id) {
        return repositorio.buscarPorId(id).orElseThrow(() -> noEncontrado(id));
    }

    @PostMapping
    public ResponseEntity<Usuario> crear(@Valid @RequestBody Usuario entrada) {
        Usuario creado = repositorio.crear(entrada);
        return ResponseEntity.created(URI.create("/api/usuarios/" + creado.idUsuario())).body(creado);
    }

    @PutMapping("/{id}")
    public Usuario actualizar(@PathVariable int id, @Valid @RequestBody Usuario entrada) {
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
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el usuario con id " + id);
    }
}