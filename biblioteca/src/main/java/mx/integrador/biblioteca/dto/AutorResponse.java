package mx.integrador.biblioteca.dto;

import java.util.List;

public record AutorResponse(Long id, String nombre, List<LibroResponse> libros) {}

