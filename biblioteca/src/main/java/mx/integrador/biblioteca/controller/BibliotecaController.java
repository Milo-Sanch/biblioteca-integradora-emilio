package mx.integrador.biblioteca.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import mx.integrador.biblioteca.dto.AutorResponse;
import mx.integrador.biblioteca.dto.LibroRequest;
import mx.integrador.biblioteca.dto.LibroResponse;
import mx.integrador.biblioteca.service.BibliotecaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BibliotecaController {
    private final BibliotecaService biblioteca;

    public BibliotecaController(BibliotecaService biblioteca) {
        this.biblioteca = biblioteca;
    }

    @GetMapping("/libros")
    public List<LibroResponse> listarLibros() {
        return biblioteca.listarLibros();
    }

    @GetMapping("/libros/{id}")
    public LibroResponse buscarLibro(@PathVariable Long id) {
        return biblioteca.buscarLibro(id);
    }

    @GetMapping("/autores/{id}/libros")
    public List<LibroResponse> librosDeAutor(@PathVariable Long id) {
        return biblioteca.librosDeAutor(id);
    }

    @GetMapping("/autores")
    public List<AutorResponse> listarAutores() {
        return biblioteca.listarAutores();
    }

    @PostMapping("/libros")
    public ResponseEntity<LibroResponse> agregarLibro(@Valid @RequestBody LibroRequest datos) {
        var libro = biblioteca.agregarLibro(datos);
        return ResponseEntity.created(URI.create("/libros/" + libro.id())).body(libro);
    }
}

