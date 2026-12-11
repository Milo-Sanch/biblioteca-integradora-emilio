# Proyecto integrador de biblioteca

Puedes consultar libros y autores desde el navegador o desde Telegram. El bot envía las consultas a Biblioteca. Biblioteca lee los datos de MySQL y le pide a Multas la tarifa diaria de cada sección.

| Qué quieres abrir | Dónde |
| --- | --- |
| Biblioteca | [Ver los libros](https://biblioteca-production-bdba7772.up.railway.app/libros) |
| Multas | [Calcular una multa de tres días](https://multas-production-978b0293.up.railway.app/multas?seccion=INFANTIL&dias=3) |
| Telegram | [@Emilio4a_Bot](https://t.me/Emilio4a_Bot) |

## 1. Servicio principal

En `biblioteca/` está la API de Spring Boot. Cada libro tiene un `autor_id` en MySQL. Varios libros pueden guardar el mismo ID de autor.

| Solicitud | Qué devuelve |
| --- | --- |
| `GET /libros` | El catálogo con HTTP `200` |
| `GET /libros/1` | El libro con HTTP `200`, o `404` si el ID no existe |
| `GET /autores` | Los autores con sus libros, incluso si tienen una lista vacía |
| `GET /autores/1/libros` | Los libros del autor con HTTP `200`, o `404` si no existe el autor |
| `POST /libros` | HTTP `201` si se guarda, `400` si los datos son inválidos o `401` si faltan credenciales válidas |

Envía el cuerpo del POST como JSON. Puedes probar con este ejemplo.

```json
{
  "titulo": "El Resplandor",
  "seccion": "GENERAL",
  "autorId": 3
}
```

## 2. Basic Auth

Puedes consultar los GET sin iniciar sesión. Para crear un libro, abre la pestaña **Authorization** de Postman, elige **Basic Auth** y llena los dos campos.

| Credenciales de prueba local | Valor |
| --- | --- |
| Usuario | `emilio` |
| Contraseña | `biblioteca-demo` |

En Railway, el usuario y la contraseña se configuran en las variables `API_USER` y `API_PASSWORD` de Biblioteca.


## 3. Servicio auxiliar de multas

En `multas/` está el servicio de Spring Boot que calcula las multas. Su única ruta es `GET /multas?seccion=INFANTIL&dias=3`. Devuelve la tarifa diaria y el total. Si recibe una sección desconocida o días negativos, responde `400`.

| Sección | Tarifa por día |
| --- | ---: |
| `INFANTIL` | $3 MXN |
| `GENERAL` | $5 MXN |
| `REFERENCIA` | $8 MXN |

Tres días de atraso en Infantil dan `{"multaPorDia":3,"multaTotal":9}`. Biblioteca solo necesita la tarifa diaria, así que consulta con `dias=0`. Si Multas no responde, Biblioteca devuelve el libro sin el campo `multaPorDia`.

## 4. Cómo correr el bot

1. Abre una terminal de PowerShell en `bot/` con Java 21 y Maven disponibles.
2. Copia `token.txt.example` como `token.txt` y pega el token de BotFather de `@Emilio4a_Bot`.
3. Copia `credenciales.txt.example` como `credenciales.txt`. Escribe en una sola línea `usuario:contraseña` con las credenciales de la API que vas a usar. Ambos archivos reales están en `.gitignore`.
4. Ejecuta estos comandos y deja abierta la terminal durante la prueba:

```powershell
$env:API_URL = 'https://biblioteca-production-bdba7772.up.railway.app'
mvn package
java -jar target/bot-1.0.0.jar
```

| Comando | Qué hace |
| --- | --- |
| `/listar` | Muestra el catálogo |
| `/buscar 1` | Busca el libro por ID |
| `/autores` | Muestra los autores y los IDs de sus libros |
| `/agregar Casa tomada \| GENERAL \| 3` | Crea un libro del autor 3 |

Si quieres probar los comandos en la terminal, agrega `--consola` después del nombre del JAR. Conserva `credenciales.txt`. Si quieres reservar `/agregar` a tu cuenta, configura `TELEGRAM_ADMIN_ID` con tu ID numérico de Telegram.

## 5. Pruebas y entrega

Importa [la colección de Postman](pruebas/Biblioteca.postman_collection.json). Usa `apiUrl` y `multasUrl` para cambiar entre los servicios locales y Railway. Al probar el POST en Railway, reemplaza las credenciales de ejemplo por las de Railway.

- **Postman.** Captura la lista, un libro por ID, el `404`, los libros de un autor y los tres POST con `401`, `401` y `201`. En una respuesta de Biblioteca debe verse `multaPorDia`.
- **Telegram.** Captura las respuestas de `/listar`, `/buscar`, `/autores` y `/agregar`.
- **Railway.** Captura los dos servicios en línea. Entrega en Classroom las dos URL, el usuario del bot, el enlace de tu repositorio y el documento con las capturas.

## Si quieres ejecutarlo en tu equipo

Instala Java 21, Maven y MySQL. Crea una base local de prueba con tu usuario administrador de MySQL:

```sql
CREATE DATABASE IF NOT EXISTS biblioteca CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'biblioteca'@'localhost' IDENTIFIED BY 'biblioteca-local';
GRANT ALL PRIVILEGES ON biblioteca.* TO 'biblioteca'@'localhost';
```

Desde la raíz del proyecto, abre una terminal para Multas:

```powershell
mvn -f multas/pom.xml spring-boot:run
```

Abre otra terminal para Biblioteca:

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/biblioteca?allowPublicKeyRetrieval=true'
$env:DB_USERNAME = 'biblioteca'
$env:DB_PASSWORD = 'biblioteca-local'
$env:API_USER = 'emilio'
$env:API_PASSWORD = 'biblioteca-demo'
$env:MULTAS_URL = 'http://localhost:8081'
mvn -f biblioteca/pom.xml spring-boot:run
```

Biblioteca escucha en el puerto `8080` y Multas en el `8081`. Biblioteca crea las tablas y carga los datos de ejemplo al iniciar. Con Node.js 22 o superior ejecuta `node --env-file-if-exists=.env pruebas/verificar.mjs` desde la raíz. El script crea un libro en el entorno indicado, así que úsalo con tu base de prueba.

## Si necesitas volver a desplegar en Railway

Usa Railpack con Java 21 y `mvn -B -ntp package` como comando de compilación. Para Biblioteca usa el directorio raíz `/biblioteca` y el comando `java -jar target/biblioteca-1.0.0.jar`. Para Multas usa `/multas` y `java -jar target/multas-1.0.0.jar`.

| Variable | Valor |
| --- | --- |
| `DB_URL` | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?allowPublicKeyRetrieval=true` |
| `DB_USERNAME` | `${{MySQL.MYSQLUSER}}` |
| `DB_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}` |
| `API_USER` y `API_PASSWORD` | Credenciales de demostración de Biblioteca |
| `MULTAS_URL` | `http://${{multas.RAILWAY_PRIVATE_DOMAIN}}:8080` |
| `PORT` | `8080` en Biblioteca y Multas |

[Configuración de Java en Railpack](https://railpack.com/languages/java) · [Variables en Railway](https://docs.railway.com/variables)
