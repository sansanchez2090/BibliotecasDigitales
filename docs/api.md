# Contrato de la API

Fuente de verdad compartida entre `backend/` y `frontend/`. Si un cambio afecta este contrato, se actualiza aquí primero.

## Convenciones

- Base: `/api`. Todas las respuestas son JSON (`application/json`).
- Autenticación: JWT en la cabecera `Authorization: Bearer <token>`.
- Fechas y horas: ISO 8601 con zona horaria de Bogotá, por ejemplo `2026-12-18T10:30:00-05:00`. Las fechas sin hora: `2027-01-09`.
- Nombres de campos en `camelCase`.

## Formato de error

Toda respuesta de error usa este cuerpo:

```json
{
  "codigo": "LIMITE_RESERVAS",
  "mensaje": "Ya tienes 3 reservas activas. Cancela una para poder reservar otro libro.",
  "campos": { "email": "no es un correo válido" }
}
```

- `codigo`: constante estable que el frontend puede usar para decidir qué mostrar.
- `mensaje`: texto en español, listo para mostrar al usuario.
- `campos`: solo en errores de validación (`VALIDACION`); mapa de campo → mensaje.

| Código | HTTP | Cuándo |
|---|---|---|
| `VALIDACION` | 400 | Datos de entrada inválidos (campos vacíos, email mal formado, contraseña corta). |
| `NO_AUTENTICADO` | 401 | Falta el token o es inválido / expiró. |
| `CREDENCIALES_INVALIDAS` | 401 | Email o contraseña incorrectos en el login. |
| `NO_ENCONTRADO` | 404 | El recurso no existe **o no pertenece al usuario** (no se revela la diferencia). |
| `EMAIL_EN_USO` | 409 | Registro con un email ya registrado. |
| `LIMITE_RESERVAS` | 409 | El usuario ya tiene 3 reservas activas. |
| `RESERVA_DUPLICADA` | 409 | El usuario ya tiene una reserva activa de ese libro (en cualquier sede). |
| `SIN_EJEMPLAR_DISPONIBLE` | 409 | La sede no tiene un ejemplar reservable de ese libro (o alguien lo reservó primero). |
| `RESERVA_NO_ACTIVA` | 409 | Se intenta cancelar una reserva ya cancelada. |

## Autenticación

El cierre de sesión no tiene endpoint: el JWT no guarda estado en el servidor, así que el frontend simplemente descarta el token.

### `POST /api/auth/registro` (público)

```json
{ "nombre": "Ana Pérez", "email": "ana@correo.com", "password": "secreta123" }
```

Reglas: `nombre` obligatorio; `email` válido y único; `password` de al menos 8 caracteres.

**201**: inicia sesión de una vez.

```json
{
  "token": "eyJhbGciOi...",
  "usuario": { "id": 1, "nombre": "Ana Pérez", "email": "ana@correo.com" }
}
```

Errores: `VALIDACION`, `EMAIL_EN_USO`.

### `POST /api/auth/login` (público)

```json
{ "email": "ana@correo.com", "password": "secreta123" }
```

**200**: mismo cuerpo que el registro. Errores: `VALIDACION`, `CREDENCIALES_INVALIDAS`.

### `GET /api/auth/me` (autenticado)

**200**

```json
{ "id": 1, "nombre": "Ana Pérez", "email": "ana@correo.com" }
```

Errores: `NO_AUTENTICADO`.

## Catálogo (público)

### `GET /api/libros?q={texto}`

Lista el catálogo. Si `q` viene, filtra por título **o** autor, sin distinguir mayúsculas ni tildes («garcia marquez» encuentra «García Márquez»). Sin `q`, devuelve todos ordenados por título.

**200**

```json
[
  {
    "id": 2,
    "titulo": "El amor en los tiempos del cólera",
    "autor": "Gabriel García Márquez",
    "genero": "Novela",
    "anio": 1985,
    "sedesDisponibles": 3
  }
]
```

`sedesDisponibles`: cuántas sedes tienen al menos un ejemplar reservable ahora.

### `GET /api/libros/{id}`

**200**

```json
{
  "id": 2,
  "titulo": "El amor en los tiempos del cólera",
  "autor": "Gabriel García Márquez",
  "genero": "Novela",
  "anio": 1985,
  "paginas": 464,
  "sinopsis": "Florentino Ariza espera más de cincuenta años...",
  "disponibilidad": [
    {
      "sede": { "id": 1, "nombre": "Sede Chapinero", "direccion": "Calle 61 # 9-41", "horario": "Lun a Sáb 8:00-20:00; Dom 10:00-16:00" },
      "estado": "PRESTADO",
      "fechaDevolucion": "2027-01-09"
    },
    {
      "sede": { "id": 5, "nombre": "Sede Teusaquillo", "direccion": "Carrera 24 # 40-55", "horario": "Lun a Sáb 8:00-20:00; Dom 10:00-17:00" },
      "estado": "DISPONIBLE",
      "fechaDevolucion": null
    }
  ]
}
```

Solo aparecen las sedes que tienen al menos un ejemplar del libro, ordenadas por nombre. El `estado` de cada sede se calcula así:

1. `DISPONIBLE`: al menos un ejemplar con estado `disponible` y sin reserva activa.
2. Si no, `PRESTADO`: al menos un ejemplar prestado; `fechaDevolucion` es la más próxima.
3. Si no, `RESERVADO`: todos sus ejemplares tienen una reserva activa.

Errores: `NO_ENCONTRADO`.

### `GET /api/sedes`

**200**

```json
[
  { "id": 1, "nombre": "Sede Chapinero", "direccion": "Calle 61 # 9-41", "horario": "Lun a Sáb 8:00-20:00; Dom 10:00-16:00", "latitud": 4.6489, "longitud": -74.0636 }
]
```

## Reservas (autenticado)

### `POST /api/reservas`

```json
{ "libroId": 2, "sedeId": 5 }
```

El servidor elige un ejemplar reservable de ese libro en esa sede. Así el frontend no necesita conocer ejemplares y no trabaja con un id que pudo quedar desactualizado.

**201**

```json
{
  "id": 10,
  "libro": { "id": 2, "titulo": "El amor en los tiempos del cólera", "autor": "Gabriel García Márquez" },
  "sede": { "id": 5, "nombre": "Sede Teusaquillo", "direccion": "Carrera 24 # 40-55", "horario": "Lun a Sáb 8:00-20:00; Dom 10:00-17:00" },
  "estado": "ACTIVA",
  "creadaEn": "2026-12-18T10:30:00-05:00",
  "fechaLimite": "2026-12-20T10:30:00-05:00"
}
```

Las reglas se validan en este orden: `LIMITE_RESERVAS` → `RESERVA_DUPLICADA` → `SIN_EJEMPLAR_DISPONIBLE`. Otros errores: `NO_AUTENTICADO`, `NO_ENCONTRADO` (libro o sede inexistente), `VALIDACION`.

### `GET /api/reservas`

Devuelve las reservas **activas** del usuario autenticado, ordenadas por `fechaLimite` ascendente.

**200**: lista de objetos con el mismo formato de la respuesta de `POST /api/reservas`.

### `DELETE /api/reservas/{id}`

Cancela una reserva del usuario autenticado. El ejemplar vuelve a estar disponible.

**204**: sin cuerpo.

Errores: `NO_ENCONTRADO` (no existe o es de otro usuario), `RESERVA_NO_ACTIVA`.
