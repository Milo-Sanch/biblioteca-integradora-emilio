package mx.integrador.bot;

import java.io.IOException;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.Scanner;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

public class Main {
    private static final String USUARIO = "Emilio4a_Bot";

    public static void main(String[] args) throws InterruptedException {
        boolean consola = Arrays.asList(args).contains("--consola");
        try {
            iniciar(consola);
        } catch (IOException | JacksonException e) {
            System.err.println("Revisa los archivos locales y que el token corresponda a @" + USUARIO + ".");
            System.exit(1);
        } catch (IllegalArgumentException e) {
            System.err.println("Revisa el formato de token.txt, credenciales.txt, API_URL y TELEGRAM_ADMIN_ID.");
            System.exit(1);
        }
    }

    private static void iniciar(boolean consola) throws IOException, InterruptedException {
        String api = System.getenv().getOrDefault("API_URL", "http://localhost:8080");
        String credenciales = leer("credenciales.txt");
        int separador = credenciales.indexOf(':');
        if (separador < 1 || separador == credenciales.length() - 1 || credenciales.lines().count() != 1) {
            throw new IllegalArgumentException();
        }
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
        var json = new JsonMapper();
        var logica = new LogicaBot(new ClienteApi(http, json, api, credenciales));

        if (consola) {
            try (var entrada = new Scanner(System.in, StandardCharsets.UTF_8)) {
                System.out.println("Modo consola. Escribe /listar, /buscar, /autores o /agregar.");
                while (entrada.hasNextLine()) {
                    System.out.println(logica.responder(entrada.nextLine(), true));
                }
            }
            return;
        }

        String token = leer("token.txt");
        if (!token.matches("[0-9]+:[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException();
        }
        var telegram = new ConexionBot(http, json, token);
        if (!telegram.usuario().equalsIgnoreCase(USUARIO)) {
            throw new IOException("Token de otro bot");
        }
        long administrador = Long.parseLong(System.getenv().getOrDefault("TELEGRAM_ADMIN_ID", "0"));
        if (administrador < 0) {
            throw new IllegalArgumentException();
        }
        System.out.println("Bot encendido. Escríbele a @" + USUARIO + ".");
        telegram.escuchar(logica, administrador);
    }

    private static String leer(String archivo) throws IOException {
        return Files.readString(Path.of(archivo), StandardCharsets.UTF_8).strip();
    }
}
