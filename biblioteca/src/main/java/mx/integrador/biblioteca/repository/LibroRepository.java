package mx.integrador.biblioteca.repository;

import java.util.List;
import mx.integrador.biblioteca.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LibroRepository extends JpaRepository<Libro, Long> {
    List<Libro> findAllByOrderByIdAsc();

    List<Libro> findByAutorIdOrderByIdAsc(Long autorId);
}

