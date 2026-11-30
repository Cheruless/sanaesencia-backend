# ADR 0001 — Monorepo Maven con tres servicios

## Contexto

El backend anterior (Kotlin + Ktor) tenía 6 servicios, 11 módulos Gradle, `build-logic`,
módulos `shared` y modo dual de storage. Solo `auth` estaba implementado; el resto
respondía 501. La complejidad excedía lo aprendido en la carrera y el proyecto fue abandonado.

## Decisión

- **Monorepo Maven** con 4 módulos: `common`, `auth-service`, `clinica-service`, `tienda-service`.
- **Tres microservicios**, no seis. Cada uno cubre un dominio coherente de la app:
  - `auth-service`: identidad, perfil y foto del paciente.
  - `clinica-service`: especialidades, especialistas, agenda y citas.
  - `tienda-service`: productos, carrito y órdenes.
- **Java 21 + Spring Boot 3.5**: stack estándar enseñado en la carrera y con abundante documentación.
- **Un solo `common`** para lo realmente compartido (JWT, RUT, errores). Nada de `build-logic`.

## Consecuencias

- Cada servicio se entiende y explica por separado.
- Maven multi-módulo es directo: un `pom.xml` padre y uno por módulo.
- Agregar un cuarto servicio futuro (ej. notificaciones) es copiar la estructura de uno existente.

## Alternativas descartadas

- **Un solo monoservicio**: no enseña microservicios ni ownership de datos.
- **6 servicios + gateway**: sobredimensionado para un proyecto de estudiante.
- **Gradle**: válido, pero Maven es más común en los tutoriales de Spring Boot.
