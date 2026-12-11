package mx.integrador.biblioteca.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mx.integrador.biblioteca.dto.AutorResponse;
import mx.integrador.biblioteca.dto.LibroRequest;
import mx.integrador.biblioteca.dto.LibroResponse;
import mx.integrador.biblioteca.model.Autor;
import mx.integrador.biblioteca.model.Libro;
import mx.integrador.biblioteca.model.Seccion;
import mx.integrador.biblioteca.repository.AutorRepository;
import mx.integrador.biblioteca.repository.LibroRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BibliotecaService {
    private final AutorRepository autores;
    private final LibroRepository libros;
    private final MultasClient multas;

    public BibliotecaService(AutorRepository autores, LibroRepository libros, MultasClient multas) {
        this.autores = autores;
        this.libros = libros;
        this.multas = multas;
    }

    public List<LibroResponse> listarLibros() {
        return convertirLibros(libros.findAllByOrderByIdAsc());
    }

    public LibroResponse buscarLibro(Long id) {
        Libro libro = libros.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro inexistente"));
        return convertirLibro(libro, multas.consultarTarifa(libro.getSeccion()));
    }

    public List<LibroResponse> librosDeAutor(Long autorId) {
        if (!autores.existsById(autorId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Autor inexistente");
        }
        return convertirLibros(libros.findByAutorIdOrderByIdAsc(autorId));
    }

    public List<AutorResponse> listarAutores() {
        List<Autor> listaAutores = autores.findAll(Sort.by("id"));
        Map<Long, List<LibroResponse>> librosPorAutor = new HashMap<>();
        for (Autor autor : listaAutores) {
            librosPorAutor.put(autor.getId(), new ArrayList<>());
        }
        for (LibroResponse libro : listarLibros()) {
            List<LibroResponse> librosDelAutor = librosPorAutor.get(libro.autorId());
            if (librosDelAutor != null) {
                librosDelAutor.add(libro);
            }
        }

        List<AutorResponse> respuesta = new ArrayList<>();
        for (Autor autor : listaAutores) {
            respuesta.add(new AutorResponse(autor.getId(), autor.getNombre(), librosPorAutor.get(autor.getId())));
        }
        return respuesta;
    }

    public LibroResponse agregarLibro(LibroRequest datos) {
        Autor autor = autores.findById(datos.autorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Autor inexistente"));
        Libro libro = new Libro(datos.titulo().strip(), datos.seccion(), autor);
        Libro guardado = libros.save(libro);
        return convertirLibro(guardado, multas.consultarTarifa(guardado.getSeccion()));
    }

    private List<LibroResponse> convertirLibros(List<Libro> lista) {
        List<LibroResponse> respuesta = new ArrayList<>();
        Map<Seccion, Integer> tarifas = new HashMap<>();
        for (Libro libro : lista) {
            Seccion seccion = libro.getSeccion();
            // Consultamos una vez por sección, incluso si el auxiliar falló y devolvió null.
            if (!tarifas.containsKey(seccion)) {
                tarifas.put(seccion, multas.consultarTarifa(seccion));
            }
            respuesta.add(convertirLibro(libro, tarifas.get(seccion)));
        }
        return respuesta;
    }

    private LibroResponse convertirLibro(Libro libro, Integer multaPorDia) {
        Autor autor = libro.getAutor();
        return new LibroResponse(libro.getId(), libro.getTitulo(), libro.getSeccion(),
                autor.getId(), autor.getNombre(), multaPorDia);
    }
}
