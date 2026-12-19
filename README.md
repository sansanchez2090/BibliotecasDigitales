# Reservas Bibliotecas Bogotá

Aplicación web para que los usuarios de una red de seis bibliotecas públicas de Bogotá busquen libros y los reserven en la sede que prefieran, para recogerlos después.

- **Backend:** Java 17, Spring Boot 4, Spring Security (JWT), Spring Data JPA, Flyway.
- **Frontend:** React, TypeScript y Vite.
- **Base de datos:** PostgreSQL 17.
- **Infraestructura:** Docker Compose y Nginx.

## Cómo levantar la aplicación

### Con Docker (recomendado)

Requisito: Docker Desktop corriendo.

```shell
git clone https://github.com/sansanchez2090/BibliotecasDigitales.git
cd BibliotecasDigitales
docker compose up --build
```

La aplicación queda disponible en **http://localhost:8081**.

- La primera construcción tarda unos minutos, porque descarga las imágenes y compila el backend y el frontend.
- Después de que los contenedores arrancan, el backend tarda unos 15 segundos en estar listo. Si en ese momento la página muestra un mensaje de error, pulsa «Reintentar».
- La base de datos empieza con el catálogo cargado (24 libros, 6 sedes y 52 ejemplares) y sin usuarios: para reservar, crea una cuenta en «Crear cuenta».

Para detener la aplicación:

```shell
docker compose down      # conserva los datos
docker compose down -v   # borra también la base de datos
```

**Variables de entorno:** el puerto, la conexión a la base de datos y la clave JWT tienen valores por defecto para desarrollo, así que no hace falta configurar nada. Para cambiarlos, copia `.env.example` como `.env` y ajusta los valores. La clave JWT debe tener al menos 32 bytes y cambiarse fuera de desarrollo.

### En modo desarrollo

1. Base de datos, desde la raíz: `docker compose up -d db`
2. Backend, desde `backend/`: `./mvnw spring-boot:run` (en Windows: `.\mvnw.cmd spring-boot:run`). Queda en el puerto 8080.
3. Frontend, desde `frontend/`: `npm install` y luego `npm run dev`. Queda en http://localhost:5173 y Vite redirige `/api` al backend.

`backend/requests.http` tiene el flujo completo de la API (registro, catálogo, reservas y casos de error) para ejecutarlo desde IntelliJ.

### Pruebas

```shell
cd backend
./mvnw verify
```

Ejecuta las pruebas unitarias y las de integración. Las de integración usan Testcontainers con un PostgreSQL real, así que necesitan Docker corriendo. Cubren:

- las reglas de reserva: máximo 3 activas, sin libro repetido, ejemplar disponible, cancelación solo por el dueño;
- la concurrencia: varios usuarios por el mismo ejemplar, un usuario con peticiones simultáneas y un caso que fuerza el índice único;
- la autenticación, el catálogo y las migraciones.

## Decisiones

El detalle está en [`docs/adr/0001-monolito-modular.md`](docs/adr/0001-monolito-modular.md), el contrato de la API en [`docs/api.md`](docs/api.md) y los diagramas en [`docs/diagramas/`](docs/diagramas/).

- **Monolito modular en lugar de microservicios.** Las reglas de reserva necesitan transacciones atómicas sobre una sola base de datos. El backend se organiza por dominio (`auth`, `catalogo`, `reservas`), y un módulo usa a otro solo a través de su servicio.
- **Se reserva un ejemplar, no un libro.** `ejemplares` resuelve la relación de muchos a muchos entre libros y sedes, y `reservas` la de usuarios con ejemplares. El modelo está en tercera forma normal, y las tablas conservan las columnas de los CSV entregados.
- **Disponibilidad derivada.** Un ejemplar se puede reservar si su estado es `disponible` y no tiene una reserva activa. No se guarda un estado «reservado» que podría contradecir la tabla de reservas.
- **Cancelación lógica.** Cancelar cambia el estado de la reserva y conserva el historial.
- **Concurrencia con dos mecanismos.** Un `SELECT ... FOR UPDATE` sobre la fila del usuario evita que peticiones simultáneas suyas se salten el límite de 3 o reserven dos veces el mismo libro. Un índice único parcial sobre las reservas activas impide que dos usuarios distintos reserven el mismo ejemplar.
- **Autenticación con JWT sin estado y contraseñas con BCrypt.** La contraseña se limita a 72 bytes, que es lo que BCrypt procesa. El cierre de sesión descarta el token en el navegador.
- **Contrato compartido.** `docs/api.md` define rutas, cuerpos y códigos de error. El backend y el frontend se construyeron contra él, y todos los errores tienen el mismo formato (`codigo`, `mensaje`, `campos`).
- **Mismo origen en Docker.** Nginx sirve el frontend y hace de proxy de `/api`, así que en Docker no se necesita CORS. El proxy conserva el `Host` original y el backend usa las cabeceras `X-Forwarded-*`.

## Lo que quedó por fuera

- **Vencimiento de reservas.** La fecha límite de 48 horas se calcula y se muestra, pero una reserva no recogida no vence sola. Haría falta un estado `VENCIDA` y una tarea programada que libere el ejemplar.
- **Dos ejemplares del mismo libro en una sede.** Si dos usuarios reservan a la vez, ambos pueden elegir el mismo ejemplar, y el segundo recibe «sin ejemplar disponible» aunque quede otro libre. Con los datos actuales no ocurre, porque ninguna sede tiene dos copias del mismo libro. Se resolvería eligiendo el ejemplar con `FOR UPDATE SKIP LOCKED`.
- **Pruebas del frontend.** Vitest y Testing Library están configurados, pero no hay pruebas escritas.
- **Healthcheck del backend.** Agregarlo requiere Spring Boot Actuator. Sin él, Nginx puede responder un error durante los primeros segundos.
- **Horario de las sedes como texto.** Para consultas como «¿está abierta ahora?» habría que separarlo en una tabla por día.
- **Préstamos y devoluciones.** El estado de cada ejemplar viene de los datos iniciales y la aplicación no lo modifica.

## Qué haría con más tiempo

- **Integración continua:** ejecutar `mvnw verify`, el lint y el build del frontend en cada push.
- **Sede más cercana:** usar las coordenadas de las sedes para ordenarlas por distancia al usuario.
- **Verificación del correo** al registrarse.
- **Pruebas de carga** sobre la creación de reservas, para medir el comportamiento del bloqueo con muchos usuarios a la vez.

## Cómo trabajé

1. Primero definí la arquitectura (ADR), el modelo de datos y el contrato de la API, antes de escribir código.
2. Diseñé los bocetos de las pantallas en Figma.
3. Construí el backend por etapas (datos, autenticación, catálogo y reservas), verificando cada una con pruebas y con `requests.http` antes de seguir.
4. Construí el frontend a partir de los bocetos y del contrato, y lo conecté al backend al final.
5. Usé Claude Code como asistente en el backend y el frontend. Los archivos `CLAUDE.md` del repositorio tienen las instrucciones que guiaron ese trabajo.