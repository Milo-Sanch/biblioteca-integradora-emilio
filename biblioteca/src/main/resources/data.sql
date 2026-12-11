INSERT INTO autores (id, nombre) VALUES
    (1, 'Antoine de Saint-Exupéry'), (2, 'Mary Shelley'), (3, 'Julio Cortázar')
    ON DUPLICATE KEY UPDATE nombre = autores.nombre;

INSERT INTO libros (id, titulo, seccion, autor_id) VALUES
    (1, 'El principito', 'INFANTIL', 1), (2, 'Frankenstein', 'GENERAL', 2)
    ON DUPLICATE KEY UPDATE titulo = libros.titulo;

