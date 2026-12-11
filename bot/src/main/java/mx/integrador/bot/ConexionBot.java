package mx.integrador.bot;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

public class ConexionBot {
    private static final int TAMANO_MENSAJE = 3900;
    private final HttpClient http;
    private final JsonMapper json;
    private final String url;

    public ConexionBot(HttpClient http, JsonMapper json, String token) {
        this.http = http;
        this.json = json;
        this.url = "https://api.telegram.org/bot" + token + "/";
    }

    public String usuario() throws IOException, InterruptedException {
        return llamar("getMe", json.createObjectNode(), 10).path("username").asText();
    }

    public void escuchar(LogicaBot logica, long administrador) throws InterruptedException {
        long offset = 0;
        while (!Thread.currentThread().isInterrupted()) {
            try {
                var solicitud = json.createObjectNode().put("offset", offset).put("timeout", 25);
                solicitud.putArray("allowed_updates").add("message");
                for (JsonNode update : llamar("getUpdates", solicitud, 35)) {
                    offset = update.path("update_id").asLong() + 1;
                    var mensaje = update.path("message");
                    var texto = mensaje.path("text");
                    if (texto.isString()) {
                        long chatId = mensaje.path("chat").path("id").asLong();
                        long usuarioId = mensaje.path("from").path("id").asLong();
                        boolean puedeAgregar = administrador == 0 || administrador == usuarioId;
                        String respuesta = logica.responder(texto.asText(), puedeAgregar);
                        enviar(chatId, respuesta);
                        if (respuesta.startsWith("Libros\n")) {
                            System.out.println("Catálogo entregado por Telegram.");
                        }
                    }
                }
            } catch (IOException | JacksonException e) {
                System.err.println("Error al comunicarse con Telegram. El bot reintentará en 3 segundos.");
                Thread.sleep(3000);
            }
        }
    }

    private void enviar(long chatId, String texto) throws IOException, InterruptedException {
        while (texto.length() > TAMANO_MENSAJE) {
            int corte = texto.lastIndexOf('\n', TAMANO_MENSAJE);
            if (corte <= 0) {
                corte = Character.isHighSurrogate(texto.charAt(TAMANO_MENSAJE - 1))
                        ? TAMANO_MENSAJE - 1 : TAMANO_MENSAJE;
            }
            llamar("sendMessage", json.createObjectNode().put("chat_id", chatId).put("text", texto.substring(0, corte)), 10);
            texto = texto.substring(corte).stripLeading();
        }
        if (!texto.isEmpty()) {
            llamar("sendMessage", json.createObjectNode().put("chat_id", chatId).put("text", texto), 10);
        }
    }

    private JsonNode llamar(String metodo, ObjectNode datos, int segundos) throws IOException, InterruptedException {
        var solicitud = HttpRequest.newBuilder(URI.create(url + metodo)).timeout(Duration.ofSeconds(segundos))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(datos))).build();
        var respuesta = http.send(solicitud, HttpResponse.BodyHandlers.ofString());
        if (respuesta.statusCode() != 200) {
            throw new IOException("Telegram devolvió HTTP " + respuesta.statusCode());
        }
        var cuerpo = json.readTree(respuesta.body());
        if (!cuerpo.path("ok").asBoolean()) {
            throw new IOException("Telegram rechazó la solicitud");
        }
        return cuerpo.path("result");
    }
}

