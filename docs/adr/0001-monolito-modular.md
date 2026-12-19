# ADR 0001: Monolito modular en lugar de microservicios

- **Autor:** Santiago Sánchez

## Contexto

La red de seis bibliotecas públicas de Bogotá necesita una aplicación web para:

1. Registrarse, iniciar sesión y cerrar sesión.
2. Ver y buscar el catálogo por título o autor sin iniciar sesión.
3. Ver el detalle de un libro y su disponibilidad en cada sede.
4. Reservar un ejemplar disponible en una sede (con sesión iniciada).
5. Ver y cancelar «Mis reservas».

Reglas de negocio que condicionan la arquitectura:

- Al reservar, el ejemplar deja de estar disponible para los demás; al cancelar, vuelve a estarlo.
- Cada usuario tiene máximo 3 reservas activas y nunca dos del mismo libro.
- La fecha límite para recoger es 48 horas después de reservar.
- Cada usuario solo ve y cancela sus propias reservas.

Restricciones técnicas: Java 17+ con Spring Boot, React con TypeScript y PostgreSQL. El alcance es pequeño (24 libros, 52 ejemplares, 6 sedes), el equipo es de una persona y el tiempo es limitado.

### Factores de decisión

- **Consistencia:** reservar implica verificar el límite de reservas, verificar que no haya otra reserva del mismo libro, verificar que el ejemplar siga libre y crear la reserva. Todo eso debe ser atómico.
- **Concurrencia:** dos usuarios no pueden reservar el mismo ejemplar a la vez.
- **Simplicidad operativa:** la aplicación debe levantarse fácilmente (idealmente con un solo `docker compose up`).
- **Mantenibilidad:** el código debe mostrar una separación clara de responsabilidades.

## Opciones consideradas

### Opción A: microservicios (servicio de autenticación + servicio de reservas)

| A favor | En contra |
|---|---|
| Despliegue y escalado independientes. | La reserva necesita la identidad del usuario: hay que validar el JWT en ambos servicios o añadir un API Gateway. |
| Separación física de responsabilidades. | Si cada servicio tiene su propia base de datos, la consistencia entre usuarios y reservas deja de ser transaccional. |
| | Más infraestructura: varios contenedores, comunicación entre servicios, CORS y configuración duplicada. |
| | Ninguno de los beneficios (equipos independientes, carga desigual) aplica a este problema. |

### Opción B: monolito modular (elegida)

| A favor | En contra |
|---|---|
| Las reglas de reserva se resuelven en una sola transacción (`@Transactional`) sobre una sola base de datos. | Un solo artefacto de despliegue: no se escala por módulo. |
| La concurrencia se controla con mecanismos de PostgreSQL (bloqueo de fila e índices únicos parciales). | Requiere disciplina para no acoplar los módulos entre sí. |
| Un solo backend, una base de datos y un frontend: fácil de levantar, probar y revisar. | |
| La separación por paquetes de dominio permite extraer un módulo a un servicio más adelante. | |

### Opción C: monolito por capas (controllers / services / repositories globales)

Es simple, pero mezcla los dominios en paquetes técnicos y hace menos visible dónde vive cada regla de negocio. Se descarta frente a la opción B, que cuesta lo mismo y se organiza mejor.

## Decisión

Se construye **un único backend Spring Boot organizado como monolito modular**, expuesto como API REST y consumido por una SPA en React con TypeScript. Una sola base de datos PostgreSQL guarda todos los datos.

Módulos (paquetes de dominio):

```
co.bibliotecas
 ├── auth/       registro, login, emisión y validación de JWT
 ├── catalogo/   libros, sedes, ejemplares, búsqueda y disponibilidad
 ├── reservas/   creación, consulta y cancelación de reservas; reglas de negocio
 └── common/     manejo de errores (@RestControllerAdvice), configuración
```

Cada módulo contiene su controlador, servicio, repositorio y DTO. Un módulo usa a otro solo a través de su servicio (por ejemplo, `reservas` usa `CatalogoService` para buscar un ejemplar reservable; no modifica `ejemplares`), nunca a través de su repositorio.

### Decisiones complementarias

- **Modelo de datos (3FN):** se reserva un **ejemplar** (copia física en una sede), no un libro. Tablas: `usuarios`, `sedes`, `libros`, `ejemplares` y `reservas`. Ver el diagrama relacional.
  - `ejemplares` resuelve la relación muchos a muchos entre `libros` y `sedes`; `reservas` resuelve la relación muchos a muchos entre `usuarios` y `ejemplares`.
  - Las columnas de `libros`, `sedes` y `ejemplares` son las mismas de los CSV entregados, para que la carga sea directa y el modelo coincida con los datos de origen.
  - `autor` y `genero` se mantienen como columnas de texto en `libros`. Se consideró extraerlos a tablas `autores` y `generos`; se descartó porque no corrige ninguna dependencia funcional (el modelo ya está en 3FN), añade joins y rompe la correspondencia con el CSV.
  - `horario` se guarda como texto porque la aplicación solo lo muestra. Separarlo en `horarios_sede(sede_id, dia, apertura, cierre)` queda como mejora futura.
- **Disponibilidad derivada:** `ejemplares.estado` conserva los valores del CSV (`disponible`, `prestado`). Un ejemplar se puede reservar si su estado es `disponible` y no tiene una reserva `ACTIVA`. No se guarda un estado `reservado` en `ejemplares`, porque duplicaría la información de `reservas` y podría contradecirla.
- **Cancelación lógica:** cancelar cambia `reservas.estado` a `CANCELADA` y registra `cancelada_en`, en lugar de borrar la fila. Las reservas activas son las que tienen `estado = 'ACTIVA'`.
- **Fecha límite almacenada:** `fecha_limite` se calcula al crear la reserva (`creada_en + 48 horas`) y se guarda. Así, si la regla cambia en el futuro, las reservas existentes conservan el plazo que se le mostró al usuario.
- **Concurrencia:** se combinan dos mecanismos dentro de la misma transacción:
  1. **Bloqueo de la fila del usuario** (`SELECT ... FROM usuarios WHERE id = ? FOR UPDATE`, con `@Lock(PESSIMISTIC_WRITE)` en JPA). Serializa las reservas de un mismo usuario, de modo que dos peticiones simultáneas (doble clic, dos pestañas) no pueden saltarse el máximo de 3 ni reservar dos veces el mismo libro.
  2. **Índice único parcial** `reservas(ejemplar_id) WHERE estado = 'ACTIVA'`. Garantiza en la base de datos que dos usuarios distintos no reserven el mismo ejemplar: la segunda inserción falla y se traduce a `SinEjemplarDisponibleException` (409 `SIN_EJEMPLAR_DISPONIBLE`).
  - Se descartó bloquear el ejemplar con `FOR UPDATE`: no protege las reglas por usuario y el índice ya resuelve el conflicto entre usuarios. También se descartó el aislamiento `SERIALIZABLE`, que obliga a reintentar transacciones y es más difícil de probar.
- **Autenticación:** Spring Security con JWT sin estado; contraseñas con `BCryptPasswordEncoder`. El catálogo es público y `/api/reservas/**` requiere autenticación.
- **Errores de negocio:** excepciones propias (`LimiteReservasException`, `ReservaDuplicadaException`, `SinEjemplarDisponibleException`, `ReservaNoActivaException`) traducidas por `GlobalExceptionHandler` a respuestas 409 con el código y el mensaje definidos en `docs/api.md`.
- **Fechas:** `timestamptz` en base de datos; se muestran en la zona `America/Bogota`. `fecha_limite = creada_en + 48 horas`.
- **Datos iniciales y esquema:** migraciones versionadas con Flyway; los CSV entregados se cargan en una migración de datos.
- **Ejecución:** Docker Compose con tres servicios (`frontend`, `backend`, `postgres`).

## Consecuencias

**Positivas**

- Las reglas de reserva son atómicas y fáciles de probar con pruebas de integración sobre una sola base de datos.
- Menos piezas que configurar y desplegar; la aplicación se levanta con un comando.
- La estructura por dominio deja claro dónde vive cada regla y facilita una futura separación.

**Negativas o riesgos**

- No hay escalado independiente por módulo. Para el volumen de seis bibliotecas no es un problema.
- Un fallo del backend afecta a toda la funcionalidad, no solo a una parte.
- Los límites entre módulos dependen de convenciones; podrían reforzarse con ArchUnit o Spring Modulith.

**Qué haría falta para revisar esta decisión**

- Que distintos equipos mantengan partes del sistema por separado.
- Que el catálogo reciba mucha más carga que las reservas y necesite escalar aparte.
- Que se integre un sistema externo (por ejemplo, el préstamo real de la biblioteca) con su propio ciclo de vida.

## Diagramas

- `docs/diagramas/arquitectura.drawio.svg`: vista de contenedores y módulos.
- `docs/diagramas/modelo-relacional.drawio.svg`: modelo entidad-relación.