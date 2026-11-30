# ADR 0002 — Autenticación JWT + refresh opaco

## Contexto

La app Android valida el login localmente contra un hash SHA-256 sin sal y permite entrar
sin contraseña si el campo está vacío. El backend anterior usaba Argon2id y un sistema de
refresh tokens con familias y detección de reuso: correcto en producción, excesivo para aprender.

## Decisión

- `auth-service` es el único dueño de las credenciales.
- Login: `POST /auth/login` con `{runNumero, runDv, password}`. El DV se valida con módulo 11.
- Contraseñas con **BCrypt** (Spring Security). No se migran los hash SHA-256 de Room.
- **Access token JWT HS256 de 24 horas**. Claims: `sub` = id del paciente, `email`, `exp`.
- **Refresh token opaco**: string aleatorio de 32 bytes guardado solo como hash SHA-256 en
  la tabla `refresh_token`, con expiración de 30 días. Al refrescar se **rota** (el anterior
  se revoca y se emite uno nuevo). El logout revoca el token.
- Los tres servicios validan el JWT con el mismo secreto (`JWT_SECRET`).

## Consecuencias

- Logout real: el refresh token revocado deja de servir.
- Sin familias ni detección de reuso: un refresh token robado se puede usar hasta que se
  revote o expire. Suficiente para un proyecto académico; se documenta como mejora futura.
- BCrypt está integrado en Spring Security: cero dependencias extra.

## Alternativas descartadas

- **Solo access token largo (7 días) sin refresh**: no hay logout real.
- **Argon2id**: requiere dependencia extra y no aporta nada didáctico frente a BCrypt.
- **Supabase Auth / OAuth2**: el objetivo es entender JWT y Spring Security a mano.
- **Login por email**: la app ya pide RUT y DV; cambiarlo obligaría a modificar la UI.
