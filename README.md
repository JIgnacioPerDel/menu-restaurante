# 🍽 Menú Restaurante

Carta digital para restaurantes con **pedidos desde la mesa mediante código QR**.

Cada mesa tiene su propio QR. El cliente lo escanea, ve la carta en el móvil y envía el pedido directamente a cocina, sin descargar ninguna app ni registrarse. El dueño del local gestiona los pedidos en tiempo real, la carta y las mesas desde un panel privado.

La demo arranca como **Guachinche La Tea**, el restaurante inventado de la web de demostración de Nacho Lab (`demos/web-restaurante`): misma carta y precios, en español, inglés, francés y alemán, con el tema visual «mantel de papel». El negocio es ficticio y la app lo avisa en todas las pantallas del cliente.

![Java](https://img.shields.io/badge/Java-21-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F) ![Angular](https://img.shields.io/badge/Angular-22-DD0031) ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-336791) ![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)

## Funcionalidades

**Cliente (móvil)**
- Carta en **4 idiomas** (español, inglés, francés y alemán): elige el del móvil y se puede cambiar arriba. Lo que el restaurante no haya traducido se muestra en español
- Carta por categorías con precios y los 14 alérgenos de declaración obligatoria. Los platos agotados se ven tachados, pero no se pueden pedir
- Botones **«Llamar al camarero»** y **«Pedir la cuenta»**: el aviso aparece al momento en el panel
- Al abrir el QR la mesa queda identificada automáticamente
- Carrito con cantidades, notas por plato («sin cebolla») y nota general
- El carrito sobrevive a recargas; se pueden hacer varios pedidos por mesa
- Seguimiento del estado de sus pedidos, que se actualiza solo

**Dueño del local (panel `/admin`)**
- Tablero de pedidos en curso (*Pendiente → En preparación → Listo → Servido*) que se refresca solo y resalta los pedidos nuevos
- Avisos de las mesas (camarero, cuenta) encima del tablero, con el tiempo que llevan esperando y un botón «Atendido»
- Historial de pedidos servidos y cancelados
- Gestión de categorías y platos, con sus traducciones y su orden en la carta; marcar un plato como agotado con un clic
- Mesas con su QR: ver, descargar, imprimir y **regenerar** (invalida el QR anterior)

## Seguridad: separación cliente / panel

El análisis completo está en [`docs/requisitos.md`](docs/requisitos.md). En resumen:

- El control de acceso se hace **en el backend** con Spring Security: `/api/admin/**` exige un **JWT** con rol `ADMIN`; el frontend solo oculta pantallas.
- El QR no contiene el número de mesa sino un **token aleatorio (UUID)**: cambiar la URL no permite pedir en nombre de otra mesa.
- El **precio lo calcula el servidor** a partir de la carta; lo que envíe el cliente se ignora.
- Un cliente solo puede consultar sus propios pedidos y solo si pertenecen a su mesa.
- Contraseñas con BCrypt; administrador y secreto JWT se configuran por variables de entorno, nunca en el código.

Todo esto está cubierto por tests de integración ([`SecurityTests`](backend/src/test/java/com/menurestaurante/SecurityTests.java), [`OrderFlowTests`](backend/src/test/java/com/menurestaurante/OrderFlowTests.java)).

## Probarlo en local

Solo necesitas Docker:

```bash
git clone https://github.com/JIgnacioPerDel/menu-restaurante.git
cd menu-restaurante
docker compose up -d --build
```

| Qué | URL |
|-----|-----|
| Pedir como cliente (Mesa 1 de demo) | http://localhost/mesa/demo |
| Carta sin mesa (solo lectura) | http://localhost/carta |
| Panel del restaurante | http://localhost/admin (usuario `admin`, contraseña `admin`) |

Arranca con la carta de Guachinche La Tea y 8 mesas de ejemplo. Abre la mesa en una ventana y el panel en otra para ver llegar los pedidos. Para ver la carta en otro idioma: http://localhost/mesa/demo?lang=en (o `fr`, `de`).

> **¿Sigue saliendo la carta antigua?** La carta de demo solo se carga si la base de datos está vacía. Si ya habías arrancado una versión anterior, su volumen de Docker conserva la carta vieja. Para empezar de cero: `docker compose down -v` (**borra los datos** de la base de datos local) y otra vez `docker compose up -d --build`.

> **Desde el móvil:** crea un `.env` con `APP_PUBLIC_URL=http://<IP-de-tu-ordenador>`, reinicia con `docker compose up -d` y escanea los QR desde *Mesas y QR*.

## Arquitectura

```
┌──────────────┐     ┌──────────────────────┐     ┌─────────────────────┐     ┌────────────┐
│ Móvil / PC   │────▶│ nginx (frontend)     │────▶│ Spring Boot (API)   │────▶│ PostgreSQL │
│ Angular SPA  │     │ SPA + proxy /api     │     │ JWT · JPA · Flyway  │     │            │
└──────────────┘     └──────────────────────┘     └─────────────────────┘     └────────────┘
```

| Capa | Tecnología |
|------|------------|
| Frontend | Angular 22 (standalone, signals, zoneless), SCSS, Vitest |
| Backend | Java 21, Spring Boot 3.5, Spring Security (JWT con Nimbus), Spring Data JPA, Bean Validation, ZXing (QR) |
| Datos | PostgreSQL 17 con migraciones Flyway (H2 en modo PostgreSQL para desarrollo y tests) |
| Infraestructura | Docker multi-stage, nginx, Docker Compose |

## Desarrollo sin Docker

```bash
# Backend (H2 en memoria, datos de demo, admin/admin)
cd backend && ./mvnw spring-boot:run

# Frontend en http://localhost:4200 (proxy de /api al backend)
cd frontend && npm install && npm start
```

Tests:

```bash
cd backend && ./mvnw test
cd frontend && npm test
```

## Configuración

Copia [`.env.example`](.env.example) a `.env`. Antes de desplegar de verdad cambia al menos `ADMIN_PASSWORD` y `JWT_SECRET` (`openssl rand -base64 48`) y pon `DEMO_DATA=false`.

### Adaptarlo a un restaurante

| Variable | Demo | Para un cliente |
|----------|------|-----------------|
| `RESTAURANT_NAME` | `La Tea` | Nombre que sale en la cabecera y en el título de la pestaña |
| `RESTAURANT_THEME` | `la-tea` | `default` (neutro) o el tema propio del cliente |
| `RESTAURANT_DEMO` | `true` | `false`: quita el aviso «Proyecto de demostración» |
| `RESTAURANT_LANGUAGES` | `es,en,fr,de` | Idiomas que se ofrecen. El español va siempre; con solo `es` no aparece el selector |
| `DEMO_DATA` | `true` | `false`: la carta se crea desde el panel |

Las traducciones de cada plato y categoría se escriben en el panel (*Carta → Editar → Traducciones*). Los textos fijos de la app (botones, avisos, estados) ya están en los 4 idiomas en `frontend/src/app/core/i18n/messages.ts`.

**Un tema nuevo** es un archivo SCSS en `frontend/src/themes/` que redefine los colores y tipografías bajo `html:root[data-theme='<nombre>']` (ver `_la-tea.scss`) y se importa en `styles.scss`. Solo afecta a las pantallas del cliente; el panel mantiene siempre el estilo neutro.

## Desplegar

Se despliega con el mismo `docker-compose.yml` en cualquier servidor con Docker (un VPS pequeño basta para un restaurante; desde unos 5 €/mes). Pasos generales:

1. Crear el `.env` del cliente con contraseñas y secreto propios, `DEMO_DATA=false` y `APP_PUBLIC_URL` con su dominio (es la URL que llevan los QR).
2. `docker compose up -d --build` en el servidor.
3. Poner HTTPS delante (por ejemplo, Caddy o un proxy con Let's Encrypt) y apuntar el dominio al servidor.
4. Imprimir los QR desde *Mesas y QR*.

Las opciones de alojamiento y sus costes se detallan aparte antes de desplegar para un cliente.

## Documentación

- [Análisis de requisitos](docs/requisitos.md): actores, requisitos funcionales, reglas de negocio, seguridad y modelo de datos
- [Backend](backend/README.md): API, perfiles y migraciones
- [Frontend](frontend/README.md): estructura y rutas
