# Reservas Bibliotecas Bogotá

## Cómo levantarla

Requiere Docker. Desde la raíz del repositorio:

```bash
docker compose up --build
```

La aplicación queda en http://localhost:8081. Nginx sirve la SPA y hace de proxy de `/api` hacia el backend, así que no hace falta CORS. El backend espera a que PostgreSQL esté sano, y Flyway crea el esquema y carga los CSV al arrancar.

Las variables (puerto, conexión a la base y clave JWT) tienen valores de desarrollo por defecto. Para cambiarlas, copia `.env.example` como `.env`. Se usa el 8081 para no chocar con el desarrollo local (Vite en 5173 y el backend en 8080).

Para empezar con la base vacía: `docker compose down -v`.

## Lo que quedó por fuera

- **Reintento cuando dos usuarios compiten por ejemplares del mismo libro en una sede.** `ReservaService` elige el ejemplar reservable de menor id. Si una sede tiene dos ejemplares libres y dos usuarios reservan a la vez, ambos pueden elegir el mismo. El índice único parcial rechaza al segundo, que recibe `SIN_EJEMPLAR_DISPONIBLE` aunque el otro ejemplar siga libre. El contrato lo admite («o alguien lo reservó primero») y el usuario puede volver a intentarlo, pero hay dos formas de evitarlo:
  - Elegir el ejemplar con `SELECT ... FOR UPDATE SKIP LOCKED` y `LIMIT 1`. Cada transacción toma un ejemplar que nadie más tiene bloqueado, así que los dos usuarios obtienen ejemplares distintos sin reintentos. El índice sigue siendo la garantía final. Exige que `catalogo` exponga esa consulta con bloqueo a través de su servicio.
  - Reintentar una vez con otro ejemplar al capturar la violación del índice. Es más simple, pero la transacción ya falló y el reintento debe hacerse en una transacción nueva.
