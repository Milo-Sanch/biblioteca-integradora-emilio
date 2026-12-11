package mx.integrador.multas.service;

import java.util.Locale;
import java.util.Map;
import mx.integrador.multas.dto.MultaResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MultaService {
    private static final Map<String, Integer> TARIFAS = Map.of(
            "INFANTIL", 3, "GENERAL", 5, "REFERENCIA", 8);

    public MultaResponse calcular(String seccion, int dias) {
        String nombreSeccion = seccion.strip().toUpperCase(Locale.ROOT);
        Integer tarifa = TARIFAS.get(nombreSeccion);
        if (tarifa == null || dias < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sección o días inválidos");
        }

        long total = (long) tarifa * dias;
        return new MultaResponse(tarifa, total);
    }
}
