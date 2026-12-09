# CLAUDE.md

Carta digital con pedidos desde la mesa por QR (producto de Nacho Lab). Como demo de portfolio arranca como **Guachinche La Tea**, el restaurante inventado de `../web-restaurante`. Requisitos en `docs/requisitos.md`.

## Commands

- `docker compose up -d --build`: todo junto en http://localhost (mesa de demo: `/mesa/demo`, panel: `/admin`, admin/admin)
- `cd backend && ./mvnw spring-boot:run`: backend en :8080 (perfil `dev`: H2, carta de La Tea, tema `la-tea`)
- `cd frontend && npm start`: frontend en http://localhost:4200 (usa `localhost`, no `127.0.0.1`: CORS solo admite `localhost`)
- `cd backend && ./mvnw test` · `cd frontend && npm test`

## Stack

Java 21 + Spring Boot 3.5 (Security JWT, JPA, Flyway; H2 en modo PostgreSQL en dev/tests) · Angular 22 (standalone, signals, zoneless, Vitest) · PostgreSQL 17 · nginx · Docker Compose.

## Conventions

- Cambios de esquema: siempre con una migración Flyway nueva (`V<n>__*.sql`); Hibernate solo valida.
- Idiomas: el español es la base (columnas de `categories`/`dishes`); `en`, `fr`, `de` van en `*_translations`. Lo no traducido se sirve en español. Los nombres de platos canarios no se traducen, solo la descripción.
- Textos fijos del cliente en `frontend/src/app/core/i18n/messages.ts` (4 idiomas, mismas claves). El panel solo está en español.
- Lo que ve el cliente (nombre, tema, aviso de demo, idiomas) se configura con `app.restaurant.*` / `RESTAURANT_*` y llega al frontend por `GET /api/public/settings`.
- Temas: un archivo por tema en `frontend/src/themes/`, bajo `html:root[data-theme='<nombre>']`. Solo afectan al layout público. El tema `la-tea` sigue el sistema visual de `../web-restaurante/DESIGN.md`: papel kraft, boli azul, letra manuscrita solo en títulos, precios y notas, sin tarjetas; los dígitos sueltos (nombre de mesa, cantidades) van en sans porque el «1» manuscrito parece una barra.
- Los avisos de mesa (camarero/cuenta) viven en memoria en `ServiceCallService`, no en la base de datos.
- Los nombres de mesa «Mesa N» se traducen en el cliente (`I18nService.tableName`); otros nombres se muestran tal cual.
- La demo es ficticia: mantener el aviso «Proyecto de demostración» mientras `RESTAURANT_DEMO=true`.
