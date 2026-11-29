# The National Gallery — Sistema Web

Proyecto académico de desarrollo web con **Spring Boot 4**, **Thymeleaf**, **Spring Data JPA** y **PostgreSQL**. Simula el sitio web de The National Gallery de Londres con páginas públicas, autenticación por roles (cliente, empleado y administrador), bitácora de auditoría y una tienda en línea.

## Tecnologías

- Java 17+
- Spring Boot 4.2.0 (Spring MVC, Spring Data JPA, Thymeleaf)
- PostgreSQL
- Maven
- HTML5, CSS3 y JavaScript mínimo

## Páginas públicas

| Ruta | Descripción |
| --- | --- |
| `/` | Portada con obras destacadas, historia y tienda |
| `/historia` | Línea de tiempo del museo |
| `/obras` | Colección con búsqueda por título, artista y sala |
| `/obras/{id}` | Detalle de una obra |
| `/tienda` | Tienda con filtros por tipo de producto |
| `/tienda/{id}` | Detalle de un producto |
| `/registro` | Registro público (perfil cliente) |
| `/login` | Inicio de sesión |

## Roles y usuarios de prueba

| Rol | Correo | Contraseña |
| --- | --- | --- |
| Administrador | `admin@nationalgallery.com` | `admin1234` |
| Empleado | `empleado@nationalgallery.com` | `empleado1234` |
| Cliente | `cliente@nationalgallery.com` | `cliente1234` |

Las contraseñas del script SQL se cifran automáticamente con BCrypt la primera vez que arranca la aplicación.

## Base de datos

El script se encuentra en [`database/script_bd_national_gallery.sql`](database/script_bd_national_gallery.sql). Crea las tablas:

- `usuarios`
- `obras`
- `historia`
- `productos`
- `compras`
- `detalle_compra`
- `bitacora`

Para ejecutarlo:

```bash
psql -h localhost -U postgres -d nationalgallery -f database/script_bd_national_gallery.sql
```

La conexión se configura en `src/main/resources/application.properties`.

## Ejecución

```bash
# Desarrollo (con PostgreSQL)
./mvnw spring-boot:run

# Desarrollo sin instalar PostgreSQL (perfil H2 en memoria)
# Windows (PowerShell):
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2"
# Linux / macOS / Git Bash:
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2

# Pruebas
./mvnw test

# Empaquetar el WAR
./mvnw -DskipTests package
```

El artefacto se genera en `target/nationalgallery.war`.

## Accesibilidad

Las páginas públicas fueron auditadas con **Google Lighthouse**:

- Accesibilidad: **100/100**
- Buenas prácticas: **100/100**
- SEO: **100/100**

Incluyen enlace para saltar al contenido, etiquetas `<label for>`, textos alternativos, contraste alto, navegación por teclado y respeto a `prefers-reduced-motion`.

## Estructura del proyecto

```
src/main/java/com/nationalgallery/nationalgallery/
├── controller/    # Login, registro, administración y páginas públicas
├── model/         # Entidades JPA
├── repository/    # Repositorios Spring Data
└── service/       # Bitácora y utilidades

src/main/resources/
├── static/css/    # Hoja de estilos compartida
├── static/img/    # Imágenes de obras, historia y productos
└── templates/     # Vistas Thymeleaf
```

## Bocetos

Bocetos (wireframes) en blanco y negro de todas las pantallas del sistema, alineados con el diseño implementado.

### Inicio

![Boceto: Inicio](docs/bocetos/01-inicio.png)

### Historia

![Boceto: Historia](docs/bocetos/02-historia.png)

### Obras

![Boceto: Obras](docs/bocetos/03-obras.png)

### Tienda

![Boceto: Tienda](docs/bocetos/04-tienda.png)

### Inicio de sesión y registro

![Boceto: Inicio de sesión y registro](docs/bocetos/05-login-registro.png)

### Cliente: Mi cuenta

![Boceto: Cliente: Mi cuenta](docs/bocetos/06-cliente-mi-cuenta.png)

### Empleado: Obras

![Boceto: Empleado: Obras](docs/bocetos/07-empleado-obras.png)

### Empleado: Compras

![Boceto: Empleado: Compras](docs/bocetos/08-empleado-compras.png)

### Administrador: Usuarios

![Boceto: Administrador: Usuarios](docs/bocetos/09-admin-usuarios.png)

### Administrador: Bitácora

![Boceto: Administrador: Bitácora](docs/bocetos/10-admin-bitacora.png)

### Administrador: Aprobar registros

![Boceto: Administrador: Aprobar registros](docs/bocetos/11-admin-aprobaciones.png)

Archivo editable en [draw.io](https://app.diagrams.net/): [`Bocetos_National_Gallery.drawio`](docs/bocetos/Bocetos_National_Gallery.drawio).

## Autores

Dylan Aguilar y Andrés Chiluisa.
