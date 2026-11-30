# ADR 0003 — Ownership de tablas y referencias por UUID

## Contexto

Cuando hay varios servicios sobre una misma base de datos, surge la tentación de crear
foreign keys entre tablas de distintos servicios (ej. `cita.paciente_id → auth.paciente.id`).
Eso acopla los servicios: si `auth-service` cambia o borra un paciente, `clinica-service` se rompe.

## Decisión

- **Un contenedor PostgreSQL, una base `sanaesencia`, un esquema por servicio**:
  `auth`, `clinica`, `tienda`.
- Cada servicio tiene sus migraciones Flyway **en su propio esquema** (con su propia
  `flyway_schema_history`), de modo que no colisionan ni se pisan entre sí.
- **Sin foreign keys entre esquemas**: `cita.paciente_id`, `carrito.paciente_id` y
  `orden.paciente_id` son columnas `uuid` planas. Cada servicio confía en que el UUID
  corresponde a un paciente válido (verificado por API cuando importa).
- Las foreign keys **dentro** de un mismo esquema sí existen (ej. `cita.especialista_id →
  clinica.especialista.id`), porque son datos del mismo dueño.

## Consecuencias

- Cada servicio puede evolucionar, migrar o incluso cambiar de base sin romper a los demás.
- `clinica-service` verifica la existencia del paciente llamando a `auth-service`
  (`GET /interno/pacientes/{id}`) al crear una cita: patrón de validación entre servicios.
- No se puede hacer `JOIN` entre esquemas desde un servicio. Si se necesita mostrar el nombre
  del paciente junto a una cita, se denormaliza o se llama a `auth-service`.
- Es una base pedagógica sólida: si más adelante cada servicio tiene su propia base de datos,
  el código casi no cambia.

## Alternativas descartadas

- **FKs cruzadas**: acoplamiento fuerte, migraciones coordinadas, caída en cascada indeseada.
- **Base de datos por servicio desde el día 1**: correcto en producción, pero tres contenedores
  Postgres y tres cadenas de conexión complican el aprendizaje sin aportar mucho ahora.
- **Una sola base sin esquemas**: las migraciones Flyway de servicios distintos colisionan
  en la misma `flyway_schema_history`.
