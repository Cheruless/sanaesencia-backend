# Arquitectura

## Objetivo

La app Android hoy persiste todo en Room local. Este backend es la **fuente de verdad**
de pacientes, catálogos, agenda y tienda. Supabase se usa únicamente para almacenar
las fotos de perfil.

## Estilo

Tres microservicios de negocio organizados como módulos de un mismo monorepo Maven.
Cada servicio tiene su proceso, su puerto y su responsabilidad; comparten la biblioteca
`common` (JWT, RUT, errores) y un mismo PostgreSQL.

```text
app Android ──▶ auth-service   :8081   (pacientes, credenciales, sesiones, foto)
            ──▶ clinica-service:8082   (especialidades, especialistas, citas)
            ──▶ tienda-service :8083   (productos, carrito, órdenes)
                        │
                        └──▶ PostgreSQL 16 · Supabase Storage
```

## Reglas clave

- **Identidad**: el paciente es el usuario. `paciente.id` es un UUID que actúa como `sub` del JWT.
- **RUT**: `run_numero bigint` + `run_dv char(1)`, única restricción `(run_numero, run_dv)`.
  El dígito verificador se valida con módulo 11 en `RutUtil`.
- **Contraseñas**: BCrypt. Nunca texto plano ni SHA-256 sin sal.
- **Sesión**: access token JWT HS256 (24 h) + refresh token opaco almacenado solo como
  hash SHA-256, con rotación simple al refrescar y revocación en logout.
- **Dinero**: pesos chilenos enteros, `numeric(10,0)` en BD y `Long` en Java.
  El precio lo fija siempre el servidor.
- **Disponibilidad**: jornada 09:00–18:00 en bloques de 30 min; una sesión de 2 bloques no
  empieza después de las 17:00; el solapamiento lo garantiza una restricción `EXCLUDE` de
  PostgreSQL sobre `cita`.
- **Ownership de datos**: cada servicio es dueño de su esquema PostgreSQL (`auth`,
  `clinica`, `tienda`) y de sus migraciones Flyway. Las referencias entre servicios son
  **solo por UUID, sin foreign keys cruzadas**: `cita.paciente_id` es un UUID plano.
  Esto es un principio central de los microservicios: cada servicio controla sus datos.

## Comunicación entre servicios

La app llama a cada servicio directamente por su puerto (sin gateway).
Hay una única llamada entre servicios: `clinica-service` consulta a `auth-service`
(`GET /interno/pacientes/{id}`) para verificar que el paciente existe al crear una cita,
reenviando el header `Authorization` del usuario.

## Despliegue

`docker-compose.yml` describe el stack completo para desarrollo y demo (Postgres + los
3 servicios). Las credenciales de Supabase se pasan por variables de entorno.

## Mejoras futuras

- API Gateway (Spring Cloud Gateway) como punto de entrada único.
- Refresh tokens con detección de reuso y revocación por dispositivo.
- Integración de la app Android con estos servicios (reemplazar Room).
