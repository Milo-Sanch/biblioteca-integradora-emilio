package mx.integrador.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import mx.integrador.biblioteca.model.Seccion;

public record LibroRequest(
        @NotBlank @Size(max = 200) String titulo,
        @NotNull Seccion seccion,
        @NotNull @Positive Long autorId) {}

