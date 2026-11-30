# API

Convenciones: `Authorization: Bearer <accessToken>` salvo los endpoints públicos de auth;
errores como `{ "error": { "code", "message", "details" } }`; fechas ISO-8601.
Los precios son pesos chilenos enteros (sin decimales).

## auth-service · puerto 8081

| Método | Ruta | Cuerpo | Respuesta | Auth |
|---|---|---|---|---|
| POST | `/auth/register` | `{runNumero, runDv, email, password, primerNombre, segundoNombre?, apellidoPaterno, apellidoMaterno, telefono, fechaNacimiento?, direccion?}` | `201 AuthResponse` | pública |
| POST | `/auth/login` | `{runNumero, runDv, password}` | `200 AuthResponse` | pública |
| POST | `/auth/refresh` | `{refreshToken}` | `200 AuthResponse` | pública |
| POST | `/auth/logout` | `{refreshToken}` | `204` | pública |
| GET | `/pacientes/me` | — | `200 PacienteDto` | JWT |
| PUT | `/pacientes/me` | datos del perfil | `200 PacienteDto` | JWT |
| POST | `/pacientes/me/foto` | `multipart archivo` (jpg/png ≤ 5 MB) | `200 {fotoUrl}` | JWT |
| DELETE | `/pacientes/me/foto` | — | `204` | JWT |
| GET | `/interno/pacientes/{id}` | — | `200 {id, nombreCompleto, email}` | JWT |

`AuthResponse = {accessToken, refreshToken, paciente}`.

Códigos de error: `DV_INVALIDO`, `DATOS_INVALIDOS`, `CREDENCIALES_INVALIDAS`,
`NO_AUTORIZADO`, `RECURSO_YA_EXISTE`.

Reglas: el DV se valida con módulo 11 (un DV incorrecto rechaza el login), la contraseña
mínima es de 4 caracteres y el teléfono tiene formato `+56 9 XXXX XXXX`.

## clinica-service · puerto 8082

| Método | Ruta | Cuerpo/Query | Respuesta |
|---|---|---|---|
| GET | `/especialidades` | — | `200 [EspecialidadDto]` |
| GET | `/especialistas` | `?especialidad=&dia=` | `200 [EspecialistaDto]` |
| GET | `/especialistas/{id}` | — | `200 EspecialistaDto` |
| GET | `/agenda/disponibilidad` | `?especialistaId=&fecha=&especialidadId=` | `200 DisponibilidadDto` |
| POST | `/citas` | `{especialistaId, especialidadId, fecha, hora, notas?}` | `201 CitaDto` |
| GET | `/citas` | `?desde=&hasta=&estado=` | `200 [CitaDto]` |
| GET | `/citas/{id}` | — | `200 CitaDto` |
| POST | `/citas/{id}/confirmar-pago` | — | `200 CitaDto` |
| POST | `/citas/{id}/cancelar` | — | `200 CitaDto` |
| POST | `/citas/{id}/realizar` | — | `200 CitaDto` |

`CitaDto = {id, especialistaId, especialistaNombre, especialidadId, especialidadNombre, fecha, hora, horaFin, duracionMinutos, precio, notas, estado}`.

Estados de cita: `PENDIENTE → CONFIRMADA` (confirmar-pago), `PENDIENTE|CONFIRMADA → CANCELADA`,
`CONFIRMADA → REALIZADA`. El precio lo fija el servidor desde la especialidad.
Códigos de error: `CITA_SOLAPADA`, `NO_PROPIETARIO`, `RECURSO_NO_ENCONTRADO`.

## tienda-service · puerto 8083

| Método | Ruta | Cuerpo | Respuesta |
|---|---|---|---|
| GET | `/productos` | `?categoria=` | `200 [ProductoDto]` |
| GET | `/productos/{id}` | — | `200 ProductoDto` |
| GET | `/carrito` | — | `200 CarritoDto` |
| POST | `/carrito/items` | `{productoId, cantidad}` | `200 CarritoDto` |
| PATCH | `/carrito/items/{id}` | `{cantidad}` | `200 CarritoDto` |
| DELETE | `/carrito/items/{id}` | — | `200 CarritoDto` |
| POST | `/checkout` | — | `201 OrdenDto` |
| POST | `/ordenes/{id}/pagar` | — | `200 OrdenDto` |
| GET | `/ordenes` | — | `200 [OrdenDto]` |
| GET | `/ordenes/{id}` | — | `200 OrdenDto` |

`CarritoDto = {items: [{id, productoId, nombre, precioUnitario, cantidad, subtotal}], total}`.
`OrdenDto = {id, estado, total, pasarela, pasarelaRef, creadoEn, pagadaEn, items}`.

Estados de orden: `PENDIENTE → PAGADA` (pago simulado). El total se calcula siempre en el servidor.
Código de error: `STOCK_INSUFICIENTE`.

## Precios

El cliente nunca envía montos: `clinica-service` fija el precio de la cita desde
`especialidad.precio_base` y `tienda-service` calcula el total del carrito desde
los precios de los productos.

## Subida de fotos

La app envía el archivo a `auth-service`; el servicio lo guarda en **Supabase Storage**
(bucket `fotos-pacientes`) y registra la URL pública en `paciente.foto_url`.
