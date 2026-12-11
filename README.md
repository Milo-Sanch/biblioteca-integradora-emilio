# Proyecto integrador de biblioteca

Este proyecto sirve para consultar libros y autores y registrar libros desde Telegram. Tiene tres partes:

- `biblioteca/` guarda los libros y autores en MySQL. Está hecho con Spring Boot.
- `multas/` calcula cuánto se cobra por atraso según la sección y los días.
- `bot/` recibe los comandos de Telegram y se los manda a la API de Biblioteca.

## Servicios en Railway

- [Biblioteca](https://biblioteca-production-bdba7772.up.railway.app/libros)
- [Multas](https://multas-production-978b0293.up.railway.app/multas?seccion=INFANTIL&dias=3)
- Bot de Telegram [@Emilio4a_Bot](https://t.me/Emilio4a_Bot)

## API de Biblioteca

| Petición | Para qué sirve |
| --- | --- |
| `GET /libros` | Ver todos los libros. |
| `GET /libros/1` | Buscar el libro con ID 1. Si el ID no existe, devuelve `404`. |
| `GET /autores` | Ver los autores y sus libros. |
| `GET /autores/1/libros` | Ver los libros del autor 1. |
| `POST /libros` | Registrar un libro. Si se guarda, devuelve `201`. |

Los GET son públicos. Para el POST usa **Basic Auth**. Las credenciales de prueba en local son `emilio` y `biblioteca-demo`. En Railway se usan los valores que se configuraron en `API_USER` y `API_PASSWORD`.

Ejemplo de JSON para registrar *Bestiario* de Julio Cortázar:

```json
{
  "titulo": "Bestiario",
  "seccion": "GENERAL",
  "autorId": 3
}
```

## Multas por sección

| Sección | Multa por día |
| --- | ---: |
| `INFANTIL` | $3 MXN |
| `GENERAL` | $5 MXN |
| `REFERENCIA` | $8 MXN |

Por ejemplo, `GET /multas?seccion=INFANTIL&dias=3` devuelve `multaPorDia: 3` y `multaTotal: 9`. Biblioteca le pide al servicio de Multas la tarifa y la muestra en `multaPorDia` al consultar los libros.

## Cómo correr el bot

1. Abre la carpeta `bot` en una terminal. Necesitas Java 21 y Maven.
2. Copia `token.txt.example` a `token.txt` y escribe el token que te dio BotFather.
3. Copia `credenciales.txt.example` a `credenciales.txt` y escribe el usuario y la contraseña de Biblioteca en una línea, con el formato `usuario:contraseña`. Git ignora los dos archivos que acabas de crear.
4. Ejecuta estos comandos en PowerShell y deja abierta la terminal mientras usas el bot.

```powershell
$env:API_URL = 'https://biblioteca-production-bdba7772.up.railway.app'
mvn package
java -jar target/bot-1.0.0.jar
```

Comandos que puedes mandar por Telegram:

- `/listar` muestra los libros.
- `/buscar 1` busca el libro con ID 1.
- `/autores` muestra los autores y sus libros.
- `/agregar Bestiario | GENERAL | 3` registra un libro del autor 3.

## Pruebas

En `pruebas/` está la [colección de Postman](pruebas/Biblioteca.postman_collection.json) y el archivo `verificar.mjs`. Puedes importar la colección en Postman o usar el script con Node.js 22 desde la raíz del proyecto.

```powershell
node --env-file-if-exists=.env pruebas/verificar.mjs
```

Si necesitas cambiar las URLs o las credenciales que usa el script, copia `.env.example` a `.env` y ajusta sus valores. La prueba de POST registra un libro en la base que estés usando.
