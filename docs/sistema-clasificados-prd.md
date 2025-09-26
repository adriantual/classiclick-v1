# Sistema de Clasificados - PRD

## Resumen ejecutivo
Aplicación web de clasificados con frontend en React y backend en Java (Spring Boot). Permite a visitantes navegar clasificados activos; a vendedores registrar cuenta, autenticar y gestionar sus clasificados; y a administradores gestionar categorías, usuarios y aprobar clasificados pendientes.

## Objetivos
- **Descubrimiento**: Permitir a cualquier visitante ver todos los clasificados en estado "Activo".
- **Autoservicio**: Vendedores administran sus clasificados y su perfil.
- **Gobernanza**: Administradores aprueban clasificados pendientes, gestionan categorías y roles de usuario.
- **Calidad**: Cobertura de pruebas ≥ 80% en backend y frontend.
- **Seguridad**: Autenticación, autorización por rol y validación de datos.

## Alcance (MVP)
- Registro, inicio/cierre de sesión. El registro asigna rol por defecto: "Vendedor".
- Listado público de clasificados con estado "Activo".
- CRUD de clasificados (cada usuario solo sobre sus propios clasificados). Estados: `ACTIVO`, `VENDIDO`, `PENDIENTE_A_CONFIRMAR`, `DESACTIVADO`.
- Perfil de usuario: ver/editar datos propios (nombre, apellido, correo, contraseña, teléfono, nombre de usuario).
- Gestión de categorías (Admin): CRUD.
- Aprobación de clasificados en estado `PENDIENTE_A_CONFIRMAR` (Admin → pasa a `ACTIVO`).
- Gestión de roles (Admin): ver usuarios y promover a "Admin".

Fuera de alcance (MVP) pero deseable futuro: imágenes múltiples, favoritos, chat, pagos, reseñas, reportes, gestión de compras dentro de la aplicación, filtrado y búsquedas de clasificados.

Importante: NO habrá lógica de compra-venta; es un sistema de publicidad.

## Principio de responsabilidad
Cada persona es responsable de sus propios clasificados: solo el propietario puede editar, desactivar/eliminar o marcar como vendido sus clasificados. El Admin no modifica clasificados ajenos; únicamente puede aprobar los pendientes de vendedores para que pasen a `ACTIVO`.

## Roles y permisos
- **Visitante**: Ver listados `ACTIVO` y detalles.
- **Vendedor**: Todo lo del visitante, más: crear (sus clasificados quedan `PENDIENTE_A_CONFIRMAR`), editar, desactivar/eliminar y consultar sus propios clasificados; ver/editar su perfil; marcar sus clasificados como `VENDIDO`.
- **Admin**: Todo lo del vendedor para sus propios clasificados (cuando crea, sus clasificados quedan `ACTIVO`), más: CRUD de categorías; aprobar clasificados `PENDIENTE_A_CONFIRMAR` de vendedores; ver todos los usuarios y asignar rol Admin.

## Historias de usuario y criterios de aceptación

### 1. Registro de usuario (rol Vendedor por defecto)
- Como visitante, quiero registrarme para crear y gestionar mis clasificados.
- Criterios de aceptación:
  - Se solicitan: nombre, apellido, correo, contraseña, teléfono, nombre de usuario.
  - El rol se asigna automáticamente a "Vendedor".
  - Validaciones: correo único y válido; nombre de usuario único.
  - No se exige complejidad de contraseña específica en MVP.
  - Al registrarse, el usuario puede iniciar sesión inmediatamente.

### 2. Autenticación (login/logout)
- Como usuario registrado, quiero iniciar y cerrar sesión de forma segura.
- Criterios de aceptación:
  - Inicio de sesión con correo o nombre de usuario + contraseña.
  - Sesión persistente con token seguro (JWT/HttpOnly cookie).
  - Cierre de sesión invalida la sesión/tokens.

### 3. Ver clasificados activos (público)
- Como visitante, quiero ver todos los clasificados activos para explorar ofertas.
- Criterios de aceptación:
  - Listado visible sin autenticación.
  - Solo se muestran anuncios con estado `ACTIVO`.

### 4. Crear clasificado (Vendedor)
- Como vendedor, quiero publicar un clasificado para ofrecer un producto/servicio.
- Criterios de aceptación:
  - Campos obligatorios: nombre, precio, descripción, categoría, imagen (1) opcional/obligatoria según UX final.
  - Estado inicial: `PENDIENTE_A_CONFIRMAR` para revisión de Admin.
  - El clasificado queda asociado al usuario autenticado.

### 4b. Crear clasificado (Admin)
- Como admin, quiero publicar mis propios clasificados de forma inmediata.
- Criterios de aceptación:
  - Campos obligatorios: nombre, precio, descripción, categoría, imagen (1) opcional/obligatoria según UX final.
  - Estado inicial: `ACTIVO` para clasificados creados por Admin.
  - El clasificado queda asociado al admin autenticado.

### 5. Editar clasificado propio (Vendedor/Admin sobre los propios)
- Como usuario, quiero editar mis clasificados para mantenerlos actualizados.
- Criterios de aceptación:
  - Solo el propietario puede editar.

### 6. Desactivar/Eliminar clasificado propio (Vendedor/Admin sobre los propios)
- Como usuario, quiero desactivar o eliminar mis clasificados.
- Criterios de aceptación:
  - Desactivar cambia estado a `DESACTIVADO`.
  - Eliminación por defecto es lógica (no física).
  - No visible al público si no está `ACTIVO`.

### 7. Marcar como vendido (solo propietario)
- Como vendedor, quiero marcar un clasificado como `VENDIDO`.
- Criterios de aceptación:
  - Solo propietario.
  - El clasificado deja de mostrarse en listados públicos de activos.

### 8. Perfil de usuario (Vendedor/Admin)
- Como usuario, quiero ver y editar mis datos de perfil.
- Criterios de aceptación:
  - Editables: nombre, apellido, teléfono, nombre de usuario, contraseña (con verificación actual si aplica).
  - El cambio de correo no requiere verificación por email en MVP.

### 9. Gestión de categorías (Admin)
- Como admin, quiero crear, editar, consultar y eliminar categorías.
- Criterios de aceptación:
  - Nombre único obligatorio.
  - No se puede eliminar si tiene clasificados asociados.

### 10. Aprobación de clasificados pendientes (Admin)
- Como admin, quiero aprobar clasificados en `PENDIENTE_A_CONFIRMAR` para que sean visibles.
- Criterios de aceptación:
  - Cambia estado a `ACTIVO`.

### 11. Gestión de usuarios y roles (Admin)
- Como admin, quiero ver usuarios y asignar rol administrador.
- Criterios de aceptación:
  - Listado con filtros básicos (puede implementarse en fases posteriores si se prioriza).
  - Acción para promover a Admin.

## Modelo de datos (propuesta)
- `Rol` (enum): `VENDEDOR`, `ADMIN`
- `EstadoClasificado` (enum): `ACTIVO`, `VENDIDO`, `PENDIENTE_A_CONFIRMAR`, `DESACTIVADO`
- `Usuario`(id, nombre, apellido, correo [único], contraseña_hash, telefono, nombre_usuario [único], rol [FK → Rol], created_at, updated_at)
- `Categoria`(id, nombre [único], created_at, updated_at)
- `Clasificado`(id, nombre, descripcion, precio_decimal, moneda [ARS], imagen_url, estado [FK → EstadoClasificado], categoria_id [FK], usuario_id [FK], created_at, updated_at, deleted_at NULLABLE)

Notas:
- Borrado lógico recomendado: `deleted_at` o bandera para `Clasificado` y eventualmente `Categoria`.
- Índices por `estado`, `categoria_id`, `precio_decimal`, texto (nombre/descripcion) para performance futura.

## API (borrador)
- Autenticación
  - POST `/api/auth/register`
  - POST `/api/auth/login`
  - POST `/api/auth/logout`
- Usuarios
  - GET `/api/users/me` | PATCH `/api/users/me`
  - GET `/api/users` (Admin) | PATCH `/api/users/{id}/role` (Admin)
- Categorías (Admin)
  - GET `/api/categories` | POST `/api/categories` | PATCH `/api/categories/{id}` | DELETE `/api/categories/{id}` (bloquea si tiene clasificados)
- Clasificados
  - GET `/api/classifieds` (público: filtra `estado=ACTIVO` por defecto)
  - GET `/api/classifieds/{id}`
  - POST `/api/classifieds` (Vendedor → estado inicial `PENDIENTE_A_CONFIRMAR`)
  - POST `/api/classifieds` (Admin → estado inicial `ACTIVO`)
  - PATCH `/api/classifieds/{id}` (solo propietario)
  - PATCH `/api/classifieds/{id}/status` (solo propietario: `VENDIDO`, `DESACTIVADO`)
  - POST `/api/classifieds/{id}/approve` (Admin → `ACTIVO` para clasificados de vendedores)
  - POST `/api/classifieds/{id}/image` (multipart/form-data: campo `image`; valida tipo/tamaño; devuelve `imagen_url`)

## Imágenes (decisión final: Backend propio)
- Opción seleccionada: almacenamiento en backend (disco o MinIO self-hosted).
- Flujo:
  - Frontend sube imagen por `multipart/form-data` al endpoint `/api/classifieds/{id}/image` con el campo `image`.
  - Backend guarda el archivo en una ruta del servidor, por ejemplo: `/uploads/classifieds/{id}/{uuid}.jpg`.
  - Backend expone una URL pública (estática) accesible, por ejemplo: `/public/images/classifieds/{id}/{uuid}.jpg` y persiste esa URL en `imagen_url`.
- Restricciones:
  - Formatos permitidos: JPG, PNG.
  - Tamaño máximo por imagen: 2MB.
  - Validaciones: verificación de tipo MIME y extensión; sanitización de nombre de archivo; limitación de dimensiones opcional.
- Seguridad/Operación:
  - Servir archivos solo en lectura mediante ruta pública dedicada.
  - Bloquear ejecución de archivos y aplicar cabeceras de cacheado razonables.
  - Tareas de limpieza (opcional) al eliminar/actualizar imagen.

## UI/UX (MVP)
- Home: listado público de clasificados activos con paginación (sin búsqueda/filtrado en MVP).
- Detalle de clasificado.
- Autenticación: registro, login.
- Panel vendedor: mis clasificados (crear/editar/desactivar/eliminar/marcar vendido), mi perfil.
- Panel admin: categorías (CRUD), aprobaciones pendientes, usuarios (listado y cambio de rol).

## Seguridad y cumplimiento
- Almacenamiento de contraseñas con hash seguro (bcrypt/argon2).
- Autorización basada en roles (RBAC) en backend y guardas en frontend.
- Validación de entrada y manejo de errores consistente.
- No se requiere verificación por email para cambio de correo en MVP.
- No se impone política de complejidad de contraseña más allá de longitud mínima (configurable) en MVP.

## Calidad y pruebas
- Cobertura mínima: 80% líneas/branches en backend y frontend.
- Tipos de pruebas: unitarias, integración (API), E2E básicas para flujos críticos.
- Requisitos de CI: verificación de cobertura y tests deben pasar para merge a ramas protegidas.

## No funcionales
- Paginación en listados.
- Disponibilidad: 99.5% (MVP).
- Performance: <500ms p95 para listados con paginación con dataset inicial.
- Observabilidad: logs estructurados.

## Métricas de éxito
- Tiempo de publicación: <2 min desde registro a primer clasificado.
- % aprobación dentro de 24h: >90%.
- Retención semanal de vendedores: >30%.

## Suposiciones
- Estado inicial de clasificados es `PENDIENTE_A_CONFIRMAR` y requiere aprobación de Admin.
- Borrado lógico para clasificados (y bloqueo de borrado de categorías con uso).
- Login con correo o nombre de usuario.
- Moneda fija: pesos argentinos (ARS). Precio con decimales.

## Decisiones confirmadas (antes abiertas)
- Eliminación: lógica (activar/desactivar) según requiera Admin.
- Imágenes: 1 imagen por clasificado en MVP. Almacenamiento en backend propio (disco/MinIO). Endpoint multipart definido.
- Cambio de correo: no requiere verificación por email.
- Complejidad de contraseña: sin requisitos adicionales en MVP.
- Auditoría: no requerida por ahora.
- Categorías: no se pueden eliminar si tienen clasificados asociados.

## Plan técnico (alto nivel)
- Backend: Java Spring Boot, API REST, JWT y roles. Persistencia JPA/Hibernate; DB relacional PostgreSQL.
- Frontend: React (Vite) con router, estado (React Query/Redux), formularios con validación.
- Infra: perfiles `dev`/`prod`, migraciones (Flyway/Liquibase), CI con gates de cobertura, pruebas unitarias e integración.

## Criterios de aceptación globales (E2E)
- Un visitante puede ver listados activos sin login, con paginación.
- Un usuario puede registrarse, iniciar sesión y crear un clasificado que queda no visible hasta aprobación.
- Un admin puede aprobar un clasificado pendiente y este aparece en el listado público.
- Un vendedor puede editar/desactivar/marcar vendido sus clasificados; no puede editar los de otros (el Admin tampoco, salvo aprobar).
- Un admin gestiona categorías y puede promover usuarios a admin.
