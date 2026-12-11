package mx.integrador.bot;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public class ClienteApi {
    private final HttpClient http;
    private final JsonMapper json;
    private final String url;
    private final String autorizacion;

    public ClienteApi(HttpClient http, JsonMapper json, String url, String credenciales) {
        this.http = http;
        this.json = json;
        this.url = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
        this.autorizacion = "Basic " + Base64.getEncoder()
                .encodeToString(credenciales.getBytes(StandardCharsets.UTF_8));
    }

    public Respuesta get(String ruta) throws IOException, InterruptedException {
        return enviar(solicitud(ruta).GET());
    }

    public Respuesta agregar(String titulo, String seccion, long autorId) throws IOException, InterruptedException {
        var libro = json.createObjectNode().put("titulo", titulo).put("seccion", seccion).put("autorId", autorId);
        return enviar(solicitud("/libros").header("Authorization", autorizacion)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(libro))));
    }

    private HttpRequest.Builder solicitud(String ruta) {
        return HttpRequest.newBuilder(URI.create(url + ruta)).timeout(Duration.ofSeconds(9));
    }

    private Respuesta enviar(HttpRequest.Builder solicitud) throws IOException, InterruptedException {
        var respuesta = http.send(solicitud.build(), HttpResponse.BodyHandlers.ofString());
        int estado = respuesta.statusCode();
        if (estado == 200 || estado == 201) {
            return new Respuesta(estado, json.readTree(respuesta.body()));
        }
        return new Respuesta(estado, null);
    }

    public record Respuesta(int estado, JsonNode datos) {}
}

