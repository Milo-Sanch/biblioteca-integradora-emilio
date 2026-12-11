package mx.integrador.biblioteca.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import mx.integrador.biblioteca.model.Seccion;

public record LibroResponse(
        Long id,
        String titulo,
        Seccion seccion,
        Long autorId,
        String autor,
        @JsonInclude(JsonInclude.Include.NON_NULL) Integer multaPorDia) {}

