package mx.integrador.bot;

import java.io.IOException;
import java.util.Locale;
import java.util.Set;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

public class LogicaBot {
    private static final String AYUDA = """
            Biblioteca
            /listar — ver el catálogo
            /buscar <id> — buscar un libro
            /autores — ver autores y sus libros
            /agregar título | sección | idAutor — registrar un libro
            Secciones: INFANTIL, GENERAL o REFERENCIA.
            """;
    private static final String USO_AGREGAR = "Ejemplo: /agregar Casa tomada | GENERAL | 3";
    private static final String API_NO_DISPONIBLE = "La API de la biblioteca no responde. Intenta más tarde.";
    private static final Set<String> SECCIONES = Set.of("INFANTIL", "GENERAL", "REFERENCIA");

    private final ClienteApi cliente;

    public LogicaBot(ClienteApi cliente) {
        this.cliente = cliente;
    }

    public String responder(String texto, boolean puedeAgregar) throws InterruptedException {
        String[] partes = texto.strip().split("\\s+", 2);
        String comando = partes[0].replaceFirst("^/", "").split("@", 2)[0].toLowerCase(Locale.ROOT);
        String argumentos = partes.length == 2 ? partes[1] : "";

        try {
            return switch (comando) {
                case "listar" -> listar();
                case "buscar" -> buscar(argumentos);
                case "autores" -> autores();
                case "agregar" -> puedeAgregar ? agregar(argumentos) : "Solo el administrador puede agregar libros.";
                default -> AYUDA;
            };
        } catch (IOException | JacksonException e) {
            return API_NO_DISPONIBLE;
        }
    }

    private String listar() throws IOException, InterruptedException {
        var respuesta = cliente.get("/libros");
        if (respuesta.estado() != 200) {
            return API_NO_DISPONIBLE;
        }
        StringBuilder texto = new StringBuilder("Libros\n");
        for (JsonNode libro : respuesta.datos()) {
            texto.append(formatoLibro(libro)).append('\n');
        }
        return respuesta.datos().isEmpty() ? "El catálogo está vacío." : texto.toString().strip();
    }

    private String buscar(String argumento) throws IOException, InterruptedException {
        long id = idPositivo(argumento);
        if (id == 0) {
            return "Escribe el ID de un libro. Ejemplo: /buscar 1";
        }
        var respuesta = cliente.get("/libros/" + id);
        return switch (respuesta.estado()) {
            case 200 -> formatoLibro(respuesta.datos());
            case 404 -> "No encontré un libro con ID " + id + ".";
            default -> API_NO_DISPONIBLE;
        };
    }

    private String autores() throws IOException, InterruptedException {
        var respuesta = cliente.get("/autores");
        if (respuesta.estado() != 200) {
            return API_NO_DISPONIBLE;
        }
        StringBuilder texto = new StringBuilder("Autores y sus libros\n");
        for (JsonNode autor : respuesta.datos()) {
            texto.append(autor.path("id").asLong()).append(". ").append(autor.path("nombre").asText()).append('\n');
            var libros = autor.path("libros");
            if (libros.isEmpty()) {
                texto.append("  Sin libros\n");
            }
            for (JsonNode libro : libros) {
                texto.append("  • ").append(libro.path("id").asLong()).append(". ")
                        .append(libro.path("titulo").asText()).append('\n');
            }
        }
        return respuesta.datos().isEmpty() ? "Todavía no hay autores." : texto.toString().strip();
    }

    private String agregar(String argumento) throws IOException, InterruptedException {
        String[] campos = argumento.split("\\|", -1);
        if (campos.length != 3) {
            return USO_AGREGAR;
        }
        String titulo = campos[0].strip();
        String seccion = campos[1].strip().toUpperCase(Locale.ROOT);
        long autorId = idPositivo(campos[2].strip());
        if (titulo.isEmpty() || titulo.length() > 200 || !SECCIONES.contains(seccion) || autorId == 0) {
            return "Revisa el título, la sección y el ID del autor. " + USO_AGREGAR;
        }
        var respuesta = cliente.agregar(titulo, seccion, autorId);
        return switch (respuesta.estado()) {
            case 201 -> "Libro agregado: " + formatoLibro(respuesta.datos());
            case 400 -> "La API rechazó los datos. Usa /autores para revisar el ID del autor.";
            case 401 -> "Las credenciales del bot para agregar libros son incorrectas.";
            default -> API_NO_DISPONIBLE;
        };
    }

    private String formatoLibro(JsonNode libro) {
        String texto = "%d. %s — %s (%s)".formatted(libro.path("id").asLong(), libro.path("titulo").asText(),
                libro.path("autor").asText(), libro.path("seccion").asText());
        var tarifa = libro.path("multaPorDia");
        return tarifa.isNumber() ? texto + " — multa $" + tarifa.asInt() + "/día" : texto;
    }

    private long idPositivo(String valor) {
        try {
            return Math.max(0, Long.parseLong(valor));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}

