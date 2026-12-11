package mx.integrador.multas.controller;

import mx.integrador.multas.dto.MultaResponse;
import mx.integrador.multas.service.MultaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MultaController {
    private final MultaService multas;

    public MultaController(MultaService multas) {
        this.multas = multas;
    }

    @GetMapping("/multas")
    public MultaResponse calcular(@RequestParam String seccion, @RequestParam int dias) {
        return multas.calcular(seccion, dias);
    }
}
