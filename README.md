# Reservas Bibliotecas Bogotá

## Lo que quedó por fuera

- **Reintento cuando dos usuarios compiten por ejemplares del mismo libro en una sede.** `ReservaService` elige el ejemplar reservable de menor id. Si una sede tiene dos ejemplares libres y dos usuarios reservan a la vez, ambos pueden elegir el mismo. El índice único parcial rechaza al segundo, que recibe `SIN_EJEMPLAR_DISPONIBLE` aunque el otro ejemplar siga libre. El contrato lo admite («o alguien lo reservó primero») y el usuario puede volver a intentarlo, pero hay dos formas de evitarlo:
  - Elegir el ejemplar con `SELECT ... FOR UPDATE SKIP LOCKED` y `LIMIT 1`. Cada transacción toma un ejemplar que nadie más tiene bloqueado, así que los dos usuarios obtienen ejemplares distintos sin reintentos. El índice sigue siendo la garantía final. Exige que `catalogo` exponga esa consulta con bloqueo a través de su servicio.
  - Reintentar una vez con otro ejemplar al capturar la violación del índice. Es más simple, pero la transacción ya falló y el reintento debe hacerse en una transacción nueva.
