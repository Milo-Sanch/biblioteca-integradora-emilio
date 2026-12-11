package mx.integrador.biblioteca.service;

import java.time.Duration;
import mx.integrador.biblioteca.model.Seccion;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class MultasClient {
    private final RestClient cliente;

    public MultasClient(@Value("${biblioteca.multas.url}") String url) {
        var solicitudes = new SimpleClientHttpRequestFactory();
        solicitudes.setConnectTimeout(Duration.ofSeconds(1));
        solicitudes.setReadTimeout(Duration.ofSeconds(1));
        cliente = RestClient.builder().baseUrl(url).requestFactory(solicitudes).build();
    }

    public Integer consultarTarifa(Seccion seccion) {
        try {
            var respuesta = cliente.get()
                    .uri("/multas?seccion={seccion}&dias=0", seccion.name())
                    .retrieve().body(Multa.class);
            return respuesta == null ? null : respuesta.multaPorDia();
        } catch (RestClientException e) {
            return null;
        }
    }

    public record Multa(Integer multaPorDia) {}
}

