# Sanaesencia Backend

Monorepo de microservicios Java Spring Boot que provee el backend de la app Android de la clínica integrativa Sanaesencia: identidad de pacientes, agenda de citas y tienda de productos.

## Funcionalidades

- **Identidad** (`auth-service`): registro y login por RUT (validación de dígito verificador con módulo 11), contraseñas con BCrypt, JWT HS256 de acceso y **refresh token opaco** (32 bytes aleatorios, guardado solo como hash SHA-256, con rotación al refrescar y revocación en logout). Perfil del paciente y foto de perfil en Supabase Storage.
- **Clínica** (`clinica-service`): especialidades, especialistas, consulta de disponibilidad de agenda y ciclo de vida de citas (crear, confirmar pago, cancelar, realizar).
- **Tienda** (`tienda-service`): productos, carrito de compras por paciente y órdenes con checkout y pago.
- **Paquete `common`**: JWT (utilidades y filtro de autenticación), validación de RUT y manejo global de errores compartido por los 3 servicios.
- Comunicación entre servicios mínima: solo `clinica-service → auth-service` (`GET /interno/pacientes/{id}`) para validar que el paciente existe al crear una cita.
- Migraciones Flyway por servicio (esquema propio, `V001__init.sql`, `V002__seed.sql`).
- Tests unitarios (16 en total): autenticación, disponibilidad, órdenes y RUT.

## Stack

Java 21 · Spring Boot 3.5.7 · Spring Security (BCrypt + JWT HS256, JJWT 0.12.6) · Spring Data JPA · Flyway · PostgreSQL 16 · Supabase Storage (solo fotos de perfil) · Docker / Docker Compose · Maven multi-módulo

## Arquitectura

Tres microservicios independientes, cada uno dueño de sus tablas (esquemas `auth`, `clinica`, `tienda` sobre una misma base PostgreSQL). Las referencias entre servicios son **solo por UUID, sin foreign keys cruzadas**.

```
app Android ──▶ auth-service   :8081   (login/JWT + refresh, perfil, foto en Supabase)
            ──▶ clinica-service:8082   (especialidades, especialistas, citas)
            ──▶ tienda-service :8083   (productos, carrito, órdenes)
                        │
                        └──▶ PostgreSQL 16 (1 base, 1 esquema por servicio)
                             Supabase Storage (fotos de perfil)

Única llamada entre servicios:
  clinica-service ──GET /interno/pacientes/{id}──▶ auth-service
```

Cada servicio gestiona sus migraciones con **Flyway** en su propio esquema (con su propia `flyway_schema_history`), de modo que no colisionan entre sí. Más detalle en [`docs/arquitectura.md`](docs/arquitectura.md), [`docs/api.md`](docs/api.md) y los ADRs en [`docs/adr/`](docs/adr/).

## Cómo ejecutarlo

Requisitos: JDK 21, Maven 3.8+, Docker y Docker Compose.

```bash
git clone https://github.com/Cheruless/sanaesencia-backend.git
cd sanaesencia-backend
cp .env.example .env
```

### Solo la base + servicios en local (desarrollo)

```bash
docker compose up postgres -d        # solo la base de datos
mvn spring-boot:run -pl auth-service # en otra terminal
mvn spring-boot:run -pl clinica-service
mvn spring-boot:run -pl tienda-service
```

### Stack completo con Docker (demo)

```bash
docker compose up --build
```

| Servicio | Puerto | Responsabilidad |
|---|---|---|
| `auth-service` | 8081 | Registro, login, JWT, perfil, foto |
| `clinica-service` | 8082 | Especialidades, especialistas, agenda y citas |
| `tienda-service` | 8083 | Productos, carrito y órdenes |
| `postgres` | 5432 | PostgreSQL 16 (1 esquema por servicio) |

Comprobación rápida con el paciente de prueba (RUT 20.781.681-7 / `test1234`):

```bash
curl -s -X POST localhost:8081/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"runNumero":20781681,"runDv":"7","password":"test1234"}'

# Usar el accessToken devuelto en las demás llamadas
curl -s localhost:8082/especialidades -H "Authorization: Bearer $TOKEN"
curl -s localhost:8083/productos -H "Authorization: Bearer $TOKEN"
```

Tests:

```bash
export JAVA_HOME=/ruta/al/jdk-21
mvn test
```

## Decisiones técnicas

1. **Monorepo Maven con 3 servicios + `common`** (ADR 0001). Un `pom.xml` padre y uno por módulo; el módulo `common` contiene solo lo realmente compartido (JWT, RUT, errores). Se descartó un monoservicio (no enseña ownership de datos) y una arquitectura de 6 servicios con gateway (sobredimensionada para aprender). Cada servicio se entiende y explica por separado, y agregar un cuarto es copiar la estructura de uno existente.
2. **JWT + refresh token opaco hasheado** (ADR 0002). Access token HS256 de 24h (`sub` = id del paciente) y refresh token aleatorio de 32 bytes guardado **solo como hash SHA-256** en BD, con rotación al refrescar y revocación en logout. Las contraseñas usan BCrypt de Spring Security (cero dependencias extra). Se descartó Argon2id y Supabase Auth para entender JWT y Spring Security a mano.
3. **Ownership de tablas y referencias por UUID** (ADR 0003). Una base PostgreSQL con un esquema por servicio, sin foreign keys entre esquemas: `cita.paciente_id`, `carrito.paciente_id` y `orden.paciente_id` son columnas `uuid` planas. Las FKs dentro de un mismo esquema sí existen. Esto evita el acoplamiento entre servicios y permite que cada uno evolucione o migre sin romper a los demás; cuando importa, la existencia del paciente se valida por API.
4. **Supabase Storage solo para fotos de perfil.** Los datos siguen en Postgres; el bucket `fotos-pacientes` guarda únicamente archivos. Si Supabase no está configurado, la API responde `503 SUPABASE_NO_CONFIGURADO` en lugar de fallar en silencio.

## Qué aprendí / próximos pasos

Aprendí a diseñar microservicios con ownership de datos (esquemas dedicados, referencias por UUID sin FKs cruzadas), a implementar autenticación completa a mano (BCrypt, JWT HS256, refresh token opaco con hash SHA-256, rotación y logout real), a versionar esquemas con Flyway por servicio y a documentar decisiones con ADRs. También a integrar un servicio externo (Supabase Storage) de forma acotada y con degradación controlada.

Próximos pasos: detección de reuso de refresh tokens (familias de tokens), tests de integración con Testcontainers, migración a bases de datos por servicio si el proyecto crece, y CI con GitHub Actions.

## Estructura

```text
common/             código compartido (JWT, RUT módulo 11, errores)
auth-service/       autenticación, perfil de paciente, foto (Supabase Storage)
clinica-service/    especialidades, especialistas, agenda y citas
tienda-service/     productos, carrito de compras y órdenes
docs/               arquitectura, API y ADRs
docker-compose.yml  stack de desarrollo y demo
```

## API (resumen)

Convenciones: `Authorization: Bearer <accessToken>` salvo auth público; errores `{ "error": { "code", "message", "details" } }`; fechas ISO-8601; precios en pesos chilenos enteros (el servidor siempre fija el monto).

| Servicio | Endpoints principales |
|---|---|
| **auth** | `POST /auth/register` · `POST /auth/login` · `POST /auth/refresh` · `POST /auth/logout` · `GET/PUT /pacientes/me` · `POST/DELETE /pacientes/me/foto` |
| **clinica** | `GET /especialidades` · `GET /especialistas` · `GET /agenda/disponibilidad` · `POST /citas` · `GET /citas` · `POST /citas/{id}/confirmar-pago` · `POST /citas/{id}/cancelar` · `POST /citas/{id}/realizar` |
| **tienda** | `GET /productos` · `GET/POST/PATCH/DELETE /carrito…` · `POST /checkout` · `POST /ordenes/{id}/pagar` · `GET /ordenes` |

Detalle completo de DTOs, estados y códigos de error en [`docs/api.md`](docs/api.md).

## Variables de entorno

Ver `.env.example`. Las más importantes:

| Variable | Descripción |
|---|---|
| `JWT_SECRET` | Secreto HS256 compartido por los 3 servicios |
| `JWT_EXPIRATION_MIN` / `REFRESH_EXPIRATION_DIAS` | Vigencia del access y refresh token |
| `SUPABASE_URL` / `SUPABASE_SERVICE_ROLE_KEY` | Credenciales de Supabase Storage (solo para fotos) |
| `SUPABASE_BUCKET` | Bucket de fotos (`fotos-pacientes`) |
| `AUTH_SERVICE_URL` | URL interna de auth-service (la usa clinica-service) |

## Fotos de perfil con Supabase

**Supabase** es un servicio en la nube. En este proyecto se usa **solo su Storage** (almacén de archivos) para las fotos de perfil. Los datos siguen en Postgres.

```
app ──POST /pacientes/me/foto──▶ auth-service ──archivo──▶ Supabase Storage
                                    └── guarda fotoUrl en Postgres
```

### Configuración (una sola vez)

1. En [supabase.com/dashboard](https://supabase.com/dashboard), abre tu proyecto.
2. **Storage** → **New bucket** → nombre `fotos-pacientes` → marcar **Public bucket** → Create.
3. **Settings → API**: copia el **Project URL** y la clave **service_role**.
4. En `.env` (no se versiona):
   ```env
   SUPABASE_URL=https://TU-PROYECTO.supabase.co
   SUPABASE_SERVICE_ROLE_KEY=eyJ...
   SUPABASE_BUCKET=fotos-pacientes
   ```
5. Reinicia `auth-service`.

⚠️ La `service_role key` tiene poder total sobre tu proyecto Supabase. Nunca la subas a GitHub ni la compartas.

### Flujo

- `POST /pacientes/me/foto` (multipart `archivo`, jpg/png ≤ 5 MB) → sube el archivo con nombre `{pacienteId}.{ext}` y devuelve `{ fotoUrl }`.
- `DELETE /pacientes/me/foto` → borra el archivo del bucket y limpia `fotoUrl`.
- Si Supabase no está configurado, la API responde `503 SUPABASE_NO_CONFIGURADO`.

## Conexión desde la app Android

En `local.properties` del proyecto Android se configuran las URLs de cada servicio (`AUTH_URL`, `CLINICA_URL`, `TIENDA_URL`) y se inyectan en `BuildConfig`:

| Destino | URL típica (demo) |
|---|---|
| Teléfono físico (misma red WiFi) | `http://<IP-LAN-de-la-PC>:8081/` |
| Emulador Android | `http://10.0.2.2:8081/` |
| PC / curl | `http://localhost:8081/` |
