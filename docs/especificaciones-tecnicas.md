# Sistema de Clasificados - Especificación Técnica (especTec)

Esta guía describe cómo implementar el sistema para cumplir el PRD `docs/sistema-de-clasificados-prd.md`, incluyendo diseño, capas, contratos de API, almacenamiento de imágenes, seguridad, base de datos, frontend y pruebas. No incluye código fuente.

## Contexto y punto de partida del repo
- Proyecto backend: Spring Boot 3.5.x (Java 17) con artefacto `com.classsiclick:v2`.
- Dependencias actuales: `spring-boot-starter` y `spring-boot-starter-test`.
- Configuración actual: `spring.application.name=v2`.
- No hay configuración de base de datos, seguridad, ni controladores definidos aún.

## Normas de implementación (obligatorias)
- Código Java limpio, eficiente y documentado; aplicar mejores prácticas Spring Boot 3.x.
- Estructura por capas: controladores, servicios, repositorios, modelos, configuraciones y excepciones (usar `@ControllerAdvice`).
- Nomenclatura: PascalCase (clases), camelCase (métodos/variables), ALL_CAPS (constantes).
- Spring Boot: usar starters, autoconfiguración, anotaciones correctas (`@SpringBootApplication`, `@RestController`, `@Service`, etc.).
- Validación: Bean Validation (`@Valid`, validadores personalizados cuando aplique).
- Configuración: `application.properties`, perfiles de entorno (dev, test, prod), `@ConfigurationProperties` para propiedades tipadas.
- Inyección: por constructor (no por campo).
- Datos: Spring Data JPA; relaciones y cascadas adecuadas; migraciones con Flyway.
- Pruebas: JUnit 5; `@SpringBootTest` para integración; `@DataJpaTest` en repos; MockMvc para web; cobertura ≥ 80%.
- Rendimiento: índices de BD, caché con Spring Cache (si procede), `@Async` para tareas no críticas.
- Seguridad: Spring Security + BCrypt; CORS cuando sea necesario; JWT.
- Registro y monitoreo: SLF4J/Logback con niveles adecuados; Spring Boot Actuator.
- Documentación API: Springdoc OpenAPI.
- Build/entornos: Maven; perfiles; Docker opcional.
- Principios: SOLID, alta cohesión, bajo acoplamiento; RESTful (métodos HTTP y códigos correctos).

## Suposiciones clave de implementación
- BD relacional: PostgreSQL.
- ORM: Spring Data JPA/Hibernate.
- Migraciones: Flyway.
- Seguridad: Spring Security con JWT usando cookie HttpOnly (SameSite=Lax/Strict en prod) + estrategia de access token corto y refresh token con rotación segura.
- Almacenamiento de imágenes: backend propio en disco (ruta configurable), 1 imagen por clasificado, 2MB, JPG/PNG.
- Moneda: ARS con decimales.
- Cobertura de tests mínima: 80% backend y frontend.
- Frontend: React (Vite), Router y React Query para datos; diseño básico.

Si alguna de estas suposiciones difiere, avisar para ajustar.

## Configuración de base de datos
- Motor: PostgreSQL.
- Nombre BD: `viedma_clasificados`.
- Usuario: `postgres`.
- Contraseña: `postgres`.
- Perfiles:
  - `dev`: base local; logs SQL visibles; CORS abierto para host de frontend local.
  - `prod`: logs ajustados; cookies seguras; CORS restringido; propiedades sensibles por variables de entorno.
- Propiedades clave: datasource URL/usuario/password; JPA `ddl-auto=validate`; Flyway enabled; multipart límite 2MB; rutas de imágenes (`storage.images.root`, mapping público `/public/images`).

## Modelo de datos (físico)
Entidades y relaciones (solo definición conceptual, no código):
- `Usuario` (1) —< `Clasificado` (N)
- `Categoria` (1) —< `Clasificado` (N)
- Enum `Rol`: `VENDEDOR`, `ADMIN`
- Enum `EstadoClasificado`: `ACTIVO`, `VENDIDO`, `PENDIENTE_A_CONFIRMAR`, `DESACTIVADO`

Campos clave sugeridos:
- `Usuario`: id (UUID), nombre, apellido, correo [único], contraseña_hash, telefono, nombre_usuario [único], rol, created_at, updated_at
- `Categoria`: id (UUID), nombre [único], created_at, updated_at
- `Clasificado`: id (UUID), nombre, descripcion, precio_decimal, moneda (ARS), imagen_url (nullable), estado, categoria_id [FK], usuario_id [FK], created_at, updated_at, deleted_at (nullable)

Índices sugeridos:
- `Clasificado`: estado, categoria_id, precio_decimal; índice de texto (si se habilita búsqueda futura)
- `Usuario`: correo único, nombre_usuario único
- `Categoria`: nombre único

## Paso a paso backend (Spring Boot)

### 1) Dependencias y configuración
- Añadir dependencias Maven: Spring Web, Spring Data JPA, PostgreSQL Driver, Flyway, Spring Security, JWT (jjwt o similar), Validation (jakarta), Spring Boot Actuator (opcional), Lombok (opcional), Springdoc-OpenAPI (opcional), soporte multipart.
- Configurar `application.properties`/`application.yml`:
  - Datasource PostgreSQL (URL, usuario, password) para `viedma_clasificados`.
  - JPA propiedades (ddl-auto=validate, naming, show-sql solo en dev).
  - Flyway habilitado.
  - Config de multipart (tamaño máx. 2MB).
  - Rutas de almacenamiento de imágenes (`storage.images.root=/uploads/classifieds` y mapeo público `/public/images`).
  - Secret/keys y expiración de JWT; rotación y expiración de refresh tokens; cookies HttpOnly con SameSite/Secure en prod.
  - Perfiles `dev`/`prod`.

### 2) Migraciones Flyway
- Crear carpetas `db/migration`.
- Migraciones iniciales:
  - V1: tablas `usuario`, `categoria`, `clasificado` con PK UUID; índices y claves únicas; `deleted_at` en `clasificado`.
  - V2: datos seed opcionales: categorías de ejemplo (opcional).

### 3) Entidades JPA y mapeos
- Entidades: `Usuario`, `Categoria`, `Clasificado`.
- Enums mapeados como `STRING`.
- Campos de auditoría `created_at`/`updated_at`.
- Borrado lógico en `Clasificado` con `deleted_at` (filtro a nivel repos/servicio).

### 4) Repositorios
- `UsuarioRepository`, `CategoriaRepository`, `ClasificadoRepository` con métodos para:
  - `Clasificado`: buscar por `estado=ACTIVO`, por propietario, por `PENDIENTE_A_CONFIRMAR`, paginación.
  - `Categoria`: nombre único.
  - `Usuario`: por correo y por nombre_usuario.

### 5) Seguridad (Spring Security + JWT)
- Roles: `VENDEDOR`, `ADMIN`.
- Endpoints públicos: registro, login, listados públicos (`GET /api/classifieds` activos, `GET /api/classifieds/{id}` si está activo).
- Endpoints autenticados: perfil (`/api/users/me`), gestión de clasificados propios, subir imagen, logout (opcional).
- Endpoints admin: categorías, aprobaciones, ver usuarios y cambiar rol.
- Filtros:
  - Filtro JWT (cookie HttpOnly) y `SecurityContext`; CORS según entorno.
  - CSRF: deshabilitado para API tokenizada.
- Autorización por endpoint (DSL HttpSecurity + `@PreAuthorize`):
  - Propietario para operar sobre sus clasificados.
  - Admin para endpoints admin; no puede editar/marcar vendidos de terceros.
- Tokens:
  - Access token de corta duración (minutos) en cookie HttpOnly.
  - Refresh token de mayor duración (días) con rotación y revocación (lista de deny o versión de token en `Usuario`).
  - Endpoints de refresh e invalidación de sesión (logout) contemplados.

### 6) DTOs y validación
- DTOs de request/response con `jakarta.validation`.
- Mapeo entidad-DTO en servicios.
- Handler global de errores.

### 7) Servicios de negocio
- `AuthService`: registro (rol VENDEDOR), login, emisión/refresh/invalidación JWT.
- `UsuarioService`: ver/editar perfil, cambio de contraseña.
- `CategoriaService` (Admin): CRUD; bloquear delete si hay clasificados.
- `ClasificadoService`:
  - Crear (Vendedor → `PENDIENTE_A_CONFIRMAR`; Admin → `ACTIVO`).
  - Editar/desactivar/eliminar/mark-as-sold: solo propietario.
  - Aprobar (Admin) pendientes de vendedores → `ACTIVO`.
  - Listados: públicos activos, por propietario, pendientes (admin), con paginación.
- `ImagenService`:
  - Guardar imagen (validar tipo/tamaño), escribir a disco, generar nombre único, devolver URL pública y actualizar `imagen_url`.
  - Reemplazar/borrar imagen previa (opcional).

### 8) Controladores REST
- `/api/auth/register` (POST), `/api/auth/login` (POST), `/api/auth/logout` (POST), `/api/auth/refresh` (POST).
- `/api/users/me` (GET/PATCH).
- `/api/users` (GET admin), `/api/users/{id}/role` (PATCH admin).
- `/api/categories` (GET/POST/PATCH/DELETE admin; delete bloquea si hay clasificados).
- `/api/classifieds` (GET activos con paginación; POST crea con estado según rol creador).
- `/api/classifieds/{id}` (GET detalle; PATCH solo propietario; DELETE lógico solo propietario).
- `/api/classifieds/{id}/status` (PATCH solo propietario: `VENDIDO`, `DESACTIVADO`).
- `/api/classifieds/{id}/approve` (POST admin → `ACTIVO` para vendedores).
- `/api/classifieds/{id}/image` (POST multipart `image` → devuelve `imagen_url`).

### 9) Contratos de API (request/response)
- Registro: datos personales + credenciales → 201 con usuario (sin contraseña) y/o login automático.
- Login: correo|nombre_usuario + contraseña → 200 + set cookies HttpOnly (access+refresh) o según política de seguridad.
- Refresh: POST `/api/auth/refresh` → 200 con rotación de refresh y nuevo access token.
- Logout: POST `/api/auth/logout` → 204 e invalidación de refresh.
- Listar activos: `page`, `size`, `sort` → 200 página de clasificados (id, nombre, precio_decimal, moneda, imagen_url, categoria, created_at).
- Crear clasificado: nombre, descripcion, precio_decimal, categoria_id → 201 (estado según rol).
- Aprobar: 200 con estado actualizado.
- Subir imagen: multipart `image` → 200 con `imagen_url`.
- Cambiar estado: body `estado` ∈ {`VENDIDO`,`DESACTIVADO`} → 200.
- Perfil y categorías/usuarios: CRUD estándar con validación.

### 10) Almacenamiento de imágenes (backend propio)
- Directorio raíz configurable: `${project}/uploads/classifieds`.
- Estructura: `/uploads/classifieds/{clasificadoId}/{uuid}.{ext}`.
- URL pública: `/public/images/classifieds/{clasificadoId}/{uuid}.{ext}` mapeada a la carpeta física.
- Validaciones: MIME JPG/PNG, tamaño ≤ 2MB, sanitización, UUID.
- Seguridad: recursos estáticos de solo lectura; cache-control básico.

### 11) Recursos estáticos
- Mapear `/public/images/**` a directorio físico y exponerlo sin autenticación.

### 12) Errores y códigos de estado
- Estructura uniforme: timestamp, path, mensaje, detalles.
- 400 validación, 401 auth, 403 autorización, 404 no encontrado, 409 conflicto, 422 negocio.

## Paso a paso frontend (React + Vite)

### 1) Setup
- Vite React; dependencias: router, React Query, axios/fetch, forms (react-hook-form + zod/yup), testing-library + vitest.
- `.env` con baseURL API.

### 2) Rutas y navegación
- Públicas: `/`, `/c/:id`, `/login`, `/register`.
- Protegidas: `/dashboard`, `/dashboard/classifieds`, `/dashboard/profile`.
- Admin: `/dashboard/categories`, `/dashboard/approvals`, `/dashboard/users`.

### 3) Estado y datos
- React Query; contexto de auth; guards por rol; cookie HttpOnly.

### 4) Vistas y flujos
- Home (activos paginados), Detalle, Registro/Login, Panel Vendedor/Admin (mis clasificados, imagen, estados), Aprobaciones, Categorías, Usuarios, Perfil.

### 5) Subida de imagen
- Input file (1 imagen), validación cliente (tipo/tamaño), upload multipart, actualizar `imagen_url`.

### 6) Diseño
- UI simple, responsive, accesible.

## Pruebas y calidad

### Backend
- Unitarias: servicios (reglas de estado, ownership, aprobación, bloqueo de categorías), ImagenService.
- Integración: controladores (contratos y autorización) con MockMvc/WebTestClient.
- Repositorios: consultas personalizadas.
- Seguridad: login, acceso por rol, denegación a no propietarios; refresh/logout.
- Cobertura: Jacoco con umbral 80% (líneas/branches) y build fail si no cumple.

### Frontend
- Unitarias: componentes de formularios, guards, utilidades.
- Integración: vistas clave con Testing Library.
- E2E básicos (opcional): login, crear clasificado (pendiente), aprobación admin, visibilidad en home.
- Cobertura: Vitest/Istanbul con umbral 80%.

## Observabilidad y DevOps
- Logs estructurados (INFO/ERROR; DEBUG en dev). Actuator habilitado.
- Perfiles dev/prod; CORS; cookies seguras en prod.
- CI: build + tests + cobertura; análisis estático opcional.

## Checklist de criterios de aceptación
- Home muestra `ACTIVO` sin login (paginación).
- Registro `VENDEDOR` por defecto; login; sesión.
- Vendedor crea → `PENDIENTE_A_CONFIRMAR`; no visible en Home.
- Admin aprueba → `ACTIVO` y visible en Home.
- Propietario edita/desactiva/elimina lógico/marca vendido; no sobre otros.
- Admin no edita/mark sold de terceros; solo aprobar y categorías/roles.
- 1 imagen (≤2MB, JPG/PNG) servida desde backend.
- Autenticación con cookie HttpOnly + access/refresh.
- Cobertura ≥80% back/front.

## Riesgos y mitigaciones
- Espacio en disco para imágenes → limpieza/rotación; backups (futuro).
- Seguridad JWT en cookie → SameSite/ Secure en prod; CORS estricto; rotación y revocación de refresh tokens.
- Integridad de datos → transacciones en servicios críticos.

## Tareas por fases
- F1: Infra backend (deps, Flyway, entidades, repos, seguridad, auth, perfiles, DB Postgres `viedma_clasificados`).
- F2: Categorías y clasificados (sin imagen) + Home/Login/Registro.
- F3: Aprobaciones, paneles, subida de imagen, recursos estáticos.
- F4: Pruebas completas, cobertura, hardening y CI.

## Decisiones técnicas finales
- IDs: UUID para `Usuario`, `Categoria` y `Clasificado`.
- Autenticación: JWT en cookie HttpOnly.
- Sesiones: access token corto + refresh token con rotación segura.

## Preguntas pendientes
- — (no hay, según decisiones anteriores).
