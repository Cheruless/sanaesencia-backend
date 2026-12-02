# Sanaesencia Backend 🌿

Monorepo de **microservicios Java Spring Boot** para la app Android de la clínica integrativa Sanaesencia.

Stack: **Java 21** · **Spring Boot 3.5** · **PostgreSQL 16** (Flyway) · **JWT HS256 + BCrypt** · **Supabase Storage** (solo fotos de perfil).

---

## Arquitectura

```
app Android ──▶ auth-service   :8081   (login/JWT, perfil, foto en Supabase)
            ──▶ clinica-service:8082   (especialidades, especialistas, citas)
            ──▶ tienda-service :8083   (productos, carrito, órdenes)
                        │
                        └──▶ PostgreSQL 16 (1 base, 1 esquema por servicio)
                             Supabase Storage (fotos de perfil)
```

Tres microservicios independientes, cada uno dueño de sus tablas (esquemas `auth`, `clinica`, `tienda`).
Las referencias entre servicios son **solo por UUID, sin foreign keys cruzadas**.

Más detalle en [`docs/arquitectura.md`](docs/arquitectura.md) y [`docs/api.md`](docs/api.md).

---

## Requisitos

- JDK 21
- Maven 3.8+
- Docker y Docker Compose (para la base de datos)

## Arranque rápido

```bash
cp .env.example .env
docker compose up postgres -d        # solo la base de datos
mvn spring-boot:run -pl auth-service # en otra terminal
mvn spring-boot:run -pl clinica-service
mvn spring-boot:run -pl tienda-service
```

O con Docker completo:

```bash
cp .env.example .env
docker compose up --build
```

## Comprobación

```bash
# Login con el paciente de prueba (RUT 20.781.681-7 / test1234)
curl -s -X POST localhost:8081/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"runNumero":20781681,"runDv":"7","password":"test1234"}'

# Usar el accessToken devuelto en las demás llamadas
curl -s localhost:8082/especialidades -H "Authorization: Bearer $TOKEN"
curl -s localhost:8083/productos -H "Authorization: Bearer $TOKEN"
```

## Estructura

```text
common/           código compartido (JWT, RUT módulo 11, errores)
auth-service/     autenticación, perfil de paciente, foto (Supabase Storage)
clinica-service/  especialidades, especialistas, agenda y citas
tienda-service/   productos, carrito de compras y órdenes
docs/             arquitectura, API y ADRs
```

## Variables de entorno

Ver `.env.example`. Las más importantes:

| Variable | Descripción |
|---|---|
| `JWT_SECRET` | Secreto HS256 compartido por los 3 servicios |
| `SUPABASE_URL` / `SUPABASE_SERVICE_ROLE_KEY` | Credenciales de Supabase Storage (solo para fotos) |
| `AUTH_SERVICE_URL` | URL interna de auth-service (la usa clinica-service) |

## Fotos de perfil con Supabase

**Supabase** es un servicio en la nube. En este proyecto se usa **solo su Storage**
(almacén de archivos) para las fotos de perfil. Los datos siguen en Postgres.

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

⚠️ La `service_role key` tiene poder total sobre tu proyecto Supabase.
Nunca la subas a GitHub ni la compartas.

### Flujo

- `POST /pacientes/me/foto` (multipart `archivo`, jpg/png ≤ 5 MB) → sube el archivo
  con nombre `{pacienteId}.{ext}` y devuelve `{ fotoUrl }`.
- `DELETE /pacientes/me/foto` → borra el archivo del bucket y limpia `fotoUrl`.
- Si Supabase no está configurado, la API responde `503 SUPABASE_NO_CONFIGURADO`.

## Tests

```bash
export JAVA_HOME=/ruta/al/jdk-21
mvn test
```

## Paciente de prueba

| Campo | Valor |
|---|---|
| RUT | 20.781.681-7 |
| Correo | exequiel.pulgar@gmail.com |
| Contraseña | test1234 |

## Flujo git

Igual que el repositorio Android: ramas `feature/*`, PR hacia `dev`, aprobación del
Scrum Master y commits en español organizados por categoría.
