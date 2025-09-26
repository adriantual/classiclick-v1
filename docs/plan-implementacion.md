# Sistema de Clasificados - Plan de Implementación por Capas (Revisado y endurecido para Cursor)

Este plan guía la implementación del PRD y la especificación técnica (sistema-de-clasificados-prd.md y sistema-de-clasificados-especTec.md) en fases pequeñas y controladas. Cada fase limita los cambios a un máximo de 3 archivos y especifica acciones precisas. El alcance es exclusivamente backend.

## Recordatorio para Cursor (global)
- Si el contexto es parcial, leer primero v2/v2/IMPLEMENTATION_NOTES.md y la sección "Contexto de la capa" de la etapa actual.
- Antes de implementar: listar Objetivo, Archivos permitidos (≤3, incluyendo tests), Criterio de aceptación, Pruebas obligatorias.
- Después de implementar: ejecutar mvn clean verify. Si pasa, actualizar IMPLEMENTATION_NOTES.md con Resumen/Decisiones/Pendientes/Próximos pasos.

## Reglas globales del plan (no ambiguas)
- Pruebas obligatorias después de cada fase. Una fase finaliza solo cuando la compilación y las pruebas pasan correctamente.
- Crear y mantener IMPLEMENTATION_NOTES.md desde Etapa 1 - Fase 1. Debe actualizarse al cierre de cada fase.
- El límite de "máx. N archivos" por fase INCLUYE archivos de test.
- Librería JWT estándar: com.nimbusds:nimbus-jose-jwt (Nimbus). Cookies: access_token y refresh_token, HttpOnly, Secure=false en dev, SameSite=Lax en dev.
- DB para pruebas de repositorio/integración: Testcontainers PostgreSQL. Smoke tests que no dependan de DB pueden ser unitarios puros.
- Actuator expuesto en dev: health, info únicamente.
- CORS habilitado solo en dev. CSRF deshabilitado para API con JWT.
- Cobertura mínima Jacoco: 80% líneas y branches; el build falla si no se alcanza.

## Estructura de carpetas (propuesta por capas)

### Backend (Spring Boot)
- v2/v2/src/main/java/com/classsiclick/v2/
  - config/ (CORS, recursos estáticos, OpenAPI, properties tipadas)
  - security/ (config de seguridad, filtros JWT, utilidades JWT)
  - exceptions/ (excepciones personalizadas y @ControllerAdvice)
  - common/ (constantes, utilidades, mapeadores)
  - models/ (entidades JPA, enums de dominio)
  - repository/ (interfaces Spring Data JPA)
  - dto/ (DTOs agrupados por dominio: auth/, users/, categories/, classifieds/)
  - service/ (servicios de dominio por módulo)
  - controllers/ (controladores REST por módulo)
  - images/ (servicios/controladores específicos de imágenes si aplica)
- v2/v2/src/main/resources/
  - application.properties
  - application-dev.properties
  - application-prod.properties
  - db/migration/ (scripts Flyway V__)
  - public/images/ (mapeo estático; sugerido en .gitignore si se configura fuera)

### Pruebas (misma estructura por capas)
- v2/v2/src/test/java/com/classsiclick/v2/
  - config/, security/, exceptions/, common/, models/, repository/, dto/, service/, controllers/, images/

---

## Etapa 1: Inicialización y configuración base

**Contexto de la capa**: Preparar el proyecto para desarrollo con dependencias, perfiles, migraciones y pipeline de pruebas. Dejar trazabilidad en IMPLEMENTATION_NOTES.md.

**Recordatorio para Cursor (de la capa)**: Si el contexto es parcial, leer IMPLEMENTATION_NOTES.md y volver aquí antes de modificar pom.xml o propiedades.

### Fase 1.1 – Dependencias, bootstrap y notas (máx. 3 archivos)

**Contexto breve de la fase**: Crear esqueleto de proyecto, propiedades base y archivo de notas.

**Recordatorio breve de la fase**:
- Objetivo: que el proyecto compile con dependencias base y notas iniciales.
- Archivos permitidos: 3 (incluye test si existiera en esta fase).
- Pruebas: no aplica aún; solo compilación.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear/editar (3)**:
- v2/v2/pom.xml: starters (Web, Data JPA, Validation, Security), PostgreSQL Driver, Flyway, Actuator, Springdoc-OpenAPI, Nimbus JWT, soporte multipart, Testcontainers (scope test), Jacoco; java.version=17.
- v2/v2/src/main/resources/application.properties: spring.application.name=v2, spring.profiles.active=dev.
- v2/v2/IMPLEMENTATION_NOTES.md: crear y documentar objetivo del proyecto, estructura por capas, cómo correr (mvn clean verify) y regla de actualizar este archivo al final de cada fase.

**Criterio de aceptación**: proyecto compila.

### Fase 1.2 – Perfiles y conexión PostgreSQL (máx. 2 archivos)

**Contexto breve de la fase**: Configurar perfiles dev y prod con datasource y límites multipart.

**Recordatorio breve de la fase**:
- Objetivo: que el perfil dev levante con Flyway habilitado.
- Archivos permitidos: 2.
- Pruebas: smoke en Fase 1.4.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a editar (2)**:
- v2/v2/src/main/resources/application-dev.properties:
  - spring.datasource.url=jdbc:postgresql://localhost:5432/viedma_clasificados
  - spring.datasource.username=postgres
  - spring.datasource.password=postgres
  - spring.jpa.hibernate.ddl-auto=validate
  - spring.jpa.show-sql=true
  - spring.flyway.enabled=true
  - spring.servlet.multipart.max-file-size=2MB
  - spring.servlet.multipart.max-request-size=2MB
  - storage.images.root=/uploads/classifieds
  - app.security.jwt.secret=<definir_en_dev_solo_para_pruebas>
  - app.security.jwt.access-token-minutes=15
  - app.security.jwt.refresh-token-days=7
- v2/v2/src/main/resources/application-prod.properties:
  - spring.datasource.url=${DB_URL}
  - spring.datasource.username=${DB_USER}
  - spring.datasource.password=${DB_PASSWORD}
  - spring.jpa.hibernate.ddl-auto=validate
  - spring.flyway.enabled=true
  - spring.servlet.multipart.max-file-size=2MB
  - spring.servlet.multipart.max-request-size=2MB
  - storage.images.root=/uploads/classifieds
  - app.security.jwt.secret=${JWT_SECRET}
  - app.security.jwt.access-token-minutes=15
  - app.security.jwt.refresh-token-days=7

**Criterio de aceptación**: perfiles configurados; aplicación levanta con dev.

### Fase 1.3 – Migraciones Flyway iniciales (máx. 2 archivos)

**Contexto breve de la fase**: Versionar esquema inicial mínimo para usuarios, categorías y clasificados.

**Recordatorio breve de la fase**:
- Objetivo: esquema aplicado vía Flyway.
- Archivos permitidos: 2.
- Pruebas: smoke en 1.4.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (2)**:
- v2/v2/src/main/resources/db/migration/V1__init_schema.sql: tablas usuario, categoria, clasificado con columnas exactas, FKs e índices mínimos. moneda CHECK 'ARS'. deleted_at solo en clasificado.
- v2/v2/src/main/resources/db/migration/V2__seed_optional.sql: opcional, insertar categorías de ejemplo.

**Criterio de aceptación**: Flyway aplica V1 (y V2 si existe) al iniciar.

### Fase 1.4 – Smoke tests de arranque (máx. 2 archivos)

**Contexto breve de la fase**: Validar arranque y esquema aplicado.

**Recordatorio breve de la fase**:
- Objetivo: confirmar arranque y tablas clave presentes.
- Archivos permitidos: 2.
- Pruebas: sí, obligatorias.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (2)**:
- v2/v2/src/test/java/com/classsiclick/v2/config/ContextLoadsTest.java: arranque con perfil dev y Flyway aplicada.
- v2/v2/src/test/java/com/classsiclick/v2/repository/MigrationsSmokeTest.java: existencia de tablas/columnas clave y unicidades (consulta simple). Testcontainers opcional aquí.

**Criterio de aceptación**: build y tests pasan.

---

## Etapa 2: Modelos de dominio (Capa models)

**Contexto de la capa**: Definir entidades JPA y enums con constraints de unicidad y timestamps. Estas entidades serán base para repositorios y servicios.

**Recordatorio para Cursor (de la capa)**: Si el contexto es parcial, leer IMPLEMENTATION_NOTES.md y revisar el script V1__init_schema.sql para alinear campos.

### Fase 2.1 – Entidades principales (máx. 3 archivos)

**Contexto breve de la fase**: Crear entidades base.

**Recordatorio breve de la fase**:
- Objetivo: entidades que reflejen 1:1 el esquema Flyway.
- Archivos permitidos: 3.
- Pruebas: en 2.2.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (3)**:
- v2/v2/src/main/java/com/classsiclick/v2/models/Usuario.java
- v2/v2/src/main/java/com/classsiclick/v2/models/Categoria.java
- v2/v2/src/main/java/com/classsiclick/v2/models/Clasificado.java

**Criterio de aceptación**: compila; mapeos y anotaciones JPA correctas.

### Fase 2.2 – Enums y validaciones básicas (máx. 2 archivos)

**Contexto breve de la fase**: Representar roles y estados con enums STRING; validaciones Bean Validation.

**Recordatorio breve de la fase**:
- Objetivo: enums y validaciones mínimas activas.
- Archivos permitidos: 2.
- Pruebas: sí, @DataJpaTest o unit tests.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear/editar (2)**:
- v2/v2/src/main/java/com/classsiclick/v2/models/Rol.java (VENDEDOR|ADMIN) y EstadoClasificado.java (ACTIVO|VENDIDO|PENDIENTE_A_CONFIRMAR|DESACTIVADO).
- v2/v2/src/test/java/com/classsiclick/v2/models/EntitiesMappingTest.java: validar mapeos básicos. Para DB real, usar Testcontainers.

**Criterio de aceptación**: pruebas de mapeo pasan.

---

## Etapa 3: Repositorios (Capa repository)

**Contexto de la capa**: Exponer consultas necesarias para servicios, con filtros por estado, propietario y soft-delete.

**Recordatorio para Cursor (de la capa)**: Mantener métodos con nombres Spring Data inequívocos; filtrar deletedAt IS NULL donde corresponda.

### Fase 3.1 – Repositorios base (máx. 3 archivos)

**Contexto breve de la fase**: Crear interfaces principales.

**Recordatorio breve de la fase**:
- Objetivo: repos listos para servicios.
- Archivos permitidos: 3.
- Pruebas: en 3.2.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (3)**:
- v2/v2/src/main/java/com/classsiclick/v2/repository/UsuarioRepository.java: findByCorreo, findByNombreUsuario.
- v2/v2/src/main/java/com/classsiclick/v2/repository/CategoriaRepository.java: findByNombre, existsByNombre.
- v2/v2/src/main/java/com/classsiclick/v2/repository/ClasificadoRepository.java: findAllByEstadoAndDeletedAtIsNull(...), findAllByUsuarioIdAndDeletedAtIsNull(...), etc.

**Criterio de aceptación**: compila; métodos generados.

### Fase 3.2 – Pruebas de repositorios (máx. 3 archivos)

**Contexto breve de la fase**: Validar unicidades y consultas.

**Recordatorio breve de la fase**:
- Objetivo: consultas correctas contra PostgreSQL real (Testcontainers).
- Archivos permitidos: 3.
- Pruebas: sí, con Testcontainers PostgreSQL.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (3)**:
- v2/v2/src/test/java/com/classsiclick/v2/repository/UsuarioRepositoryTest.java.
- v2/v2/src/test/java/com/classsiclick/v2/repository/CategoriaRepositoryTest.java.
- v2/v2/src/test/java/com/classsiclick/v2/repository/ClasificadoRepositoryTest.java.

**Criterio de aceptación**: todas las pruebas pasan.

---

## Etapa 4: DTOs y contratos (Capa dto)

**Contexto de la capa**: Definir contratos de entrada/salida desacoplados del modelo.

**Recordatorio para Cursor (de la capa)**: Usar jakarta.validation en DTOs. No exponer entidades directamente.

### Fase 4.1 – DTOs de Auth y Users (máx. 3 archivos)

**Contexto breve de la fase**: Soporte a registro/login y perfil básico.

**Recordatorio breve de la fase**:
- Objetivo: DTOs validados; sin lógica.
- Archivos permitidos: 3.
- Pruebas: validación Bean Validation.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (3)**:
- v2/v2/src/main/java/com/classsiclick/v2/dto/auth/AuthDtos.java (RegisterRequest, LoginRequest, UserResponse, TokensResponse si aplica).
- v2/v2/src/main/java/com/classsiclick/v2/dto/users/UserDtos.java (perfil: ver/editar, cambio contraseña).
- v2/v2/src/test/java/com/classsiclick/v2/dto/DtoValidationTest.java (validaciones Bean Validation sobre DTOs).

**Criterio de aceptación**: validaciones pasan.

### Fase 4.2 – DTOs de Categorías y Clasificados (máx. 2 archivos)

**Contexto breve de la fase**: Contratos de negocio para admin y vendedores.

**Recordatorio breve de la fase**:
- Objetivo: DTOs consistentes con servicios planificados.
- Archivos permitidos: 2.
- Pruebas: compilación y validaciones básicas.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (2)**:
- v2/v2/src/main/java/com/classsiclick/v2/dto/categories/CategoriaDtos.java.
- v2/v2/src/main/java/com/classsiclick/v2/dto/classifieds/ClasificadoDtos.java.

**Criterio de aceptación**: compila; validaciones agregadas donde corresponda.

---

## Etapa 5: Seguridad y autenticación (Capas security + parte de service y controllers para auth)

**Contexto de la capa**: Proveer autenticación basada en JWT en cookies HttpOnly, reglas de autorización y CORS para dev.

**Recordatorio para Cursor (de la capa)**: Usar Nimbus JWT. Cookies access_token y refresh_token con expiraciones 15 min y 7 días respectivamente; rotación segura de refresh.

### Fase 5.1 – Configuración de seguridad (máx. 3 archivos)

**Contexto breve de la fase**: Definir reglas y filtro JWT.

**Recordatorio breve de la fase**:
- Objetivo: endpoints públicos/privados correctamente protegidos.
- Archivos permitidos: 3.
- Pruebas: en 5.3; smoke permitido manual.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (3)**:
- v2/v2/src/main/java/com/classsiclick/v2/security/SecurityConfig.java: reglas explícitas.
- v2/v2/src/main/java/com/classsiclick/v2/security/JwtAuthenticationFilter.java.
- v2/v2/src/main/java/com/classsiclick/v2/security/JwtService.java.

**Criterio de aceptación**: aplicación levanta; endpoints públicos accesibles, protegidos denegados.

### Fase 5.2 – Auth API (máx. 3 archivos)

**Contexto breve de la fase**: Endpoints de auth y servicio asociado.

**Recordatorio breve de la fase**:
- Objetivo: flujos register/login/refresh/logout operativos con cookies.
- Archivos permitidos: 3.
- Pruebas: sí, MockMvc y unit tests.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (3)**:
- v2/v2/src/main/java/com/classsiclick/v2/controllers/AuthController.java.
- v2/v2/src/main/java/com/classsiclick/v2/service/AuthService.java (BCrypt, cookies HttpOnly, rotación refresh).
- v2/v2/src/test/java/com/classsiclick/v2/security/AuthControllerTest.java (flujos registro/login/refresh/logout y cookies).

**Criterio de aceptación**: pruebas pasan.

### Fase 5.3 – Pruebas de seguridad adicionales (máx. 2 archivos)

**Contexto breve de la fase**: Cobertura de reglas de acceso y expiraciones.

**Recordatorio breve de la fase**:
- Objetivo: cobertura sólida de reglas y expiraciones.
- Archivos permitidos: 2.
- Pruebas: sí.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (2)**:
- v2/v2/src/test/java/com/classsiclick/v2/security/SecurityConfigTest.java.
- v2/v2/src/test/java/com/classsiclick/v2/security/JwtServiceTest.java.

**Criterio de aceptación**: pruebas pasan.

---

## Etapa 6: Servicios de negocio (Capa service)

**Contexto de la capa**: Implementar reglas de negocio para categorías, clasificados y usuarios, usando repositorios y DTOs.

**Recordatorio para Cursor (de la capa)**: Respetar ownership: solo el propietario modifica su clasificado; Admin solo aprueba.

### Fase 6.1 – Categorías: servicio (máx. 2 archivos)

**Contexto breve de la fase**: CRUD con bloqueo por uso.

**Recordatorio breve de la fase**:
- Objetivo: prevenir eliminación si hay clasificados asociados.
- Archivos permitidos: 2.
- Pruebas: sí.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (2)**:
- v2/v2/src/main/java/com/classsiclick/v2/service/CategoriaService.java.
- v2/v2/src/test/java/com/classsiclick/v2/service/CategoriaServiceTest.java.

**Criterio de aceptación**: pruebas pasan.

### Fase 6.2 – Clasificados: servicio (máx. 2 archivos)

**Contexto breve de la fase**: Creación según rol, ownership, aprobar, listados paginados, borrado lógico.

**Recordatorio breve de la fase**:
- Objetivo: estados correctos por rol y operaciones del propietario.
- Archivos permitidos: 2.
- Pruebas: sí.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (2)**:
- v2/v2/src/main/java/com/classsiclick/v2/service/ClasificadoService.java.
- v2/v2/src/test/java/com/classsiclick/v2/service/ClasificadoServiceTest.java.

**Criterio de aceptación**: pruebas pasan.

### Fase 6.3 – Usuarios (perfil): servicio (máx. 2 archivos)

**Contexto breve de la fase**: Ver/editar perfil, cambio de contraseña.

**Recordatorio breve de la fase**:
- Objetivo: edición segura, cambio de contraseña con verificación.
- Archivos permitidos: 2.
- Pruebas: sí.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (2)**:
- v2/v2/src/main/java/com/classsiclick/v2/service/UserService.java.
- v2/v2/src/test/java/com/classsiclick/v2/service/UserServiceTest.java.

**Criterio de aceptación**: pruebas pasan.

---

## Etapa 7: Controladores (Capa controllers)

**Contexto de la capa**: Exponer API REST con contratos definidos, seguridad aplicada y validaciones.

**Recordatorio para Cursor (de la capa)**: Validar inputs con DTOs anotados; devolver códigos HTTP correctos.

### Fase 7.1 – Categorías (Admin) – Controlador (máx. 2 archivos)

**Contexto breve de la fase**: Endpoints admin de categorías.

**Recordatorio breve de la fase**:
- Objetivo: CRUD admin con validaciones y bloqueo por uso.
- Archivos permitidos: 2.
- Pruebas: sí, MockMvc.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (2)**:
- v2/v2/src/main/java/com/classsiclick/v2/controllers/CategoriaController.java.
- v2/v2/src/test/java/com/classsiclick/v2/controllers/CategoriaControllerTest.java.

**Criterio de aceptación**: pruebas pasan.

### Fase 7.2 – Clasificados – Controlador (máx. 2 archivos)

**Contexto breve de la fase**: Endpoints públicos y de propietario/admin con reglas de estado.

**Recordatorio breve de la fase**:
- Objetivo: listados públicos ACTIVO, detalle condicionado, mutaciones solo propietario, aprobar solo admin.
- Archivos permitidos: 2.
- Pruebas: sí, MockMvc.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (2)**:
- v2/v2/src/main/java/com/classsiclick/v2/controllers/ClasificadoController.java.
- v2/v2/src/test/java/com/classsiclick/v2/controllers/ClasificadoControllerTest.java.

**Criterio de aceptación**: pruebas pasan.

### Fase 7.3 – Usuarios (perfil/admin) – Controladores (máx. 3 archivos)

**Contexto breve de la fase**: Perfil del usuario y administración básica.

**Recordatorio breve de la fase**:
- Objetivo: /api/users/me y administración mínima (listar, promover a ADMIN).
- Archivos permitidos: 3.
- Pruebas: sí, MockMvc.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (3)**:
- v2/v2/src/main/java/com/classsiclick/v2/controllers/UserController.java (/api/users/me).
- v2/v2/src/main/java/com/classsiclick/v2/controllers/AdminUserController.java (listar usuarios y promover a ADMIN).
- v2/v2/src/test/java/com/classsiclick/v2/controllers/AdminUserControllerTest.java.

**Criterio de aceptación**: pruebas pasan.

---

## Etapa 8: Imágenes (Capas images + soporte en service/controllers)

**Contexto de la capa**: Manejar almacenamiento de imágenes en disco y exposición estática.

**Recordatorio para Cursor (de la capa)**: Validar tipo (JPG/PNG) y tamaño (≤2MB). Generar nombre único. Guardar en storage.images.root.

### Fase 8.1 – Servicio de imágenes y recursos estáticos (máx. 2 archivos)

**Contexto breve de la fase**: Guardado, validación y mapeo estático.

**Recordatorio breve de la fase**:
- Objetivo: persistir archivo y devolver URL pública /public/images/....
- Archivos permitidos: 2.
- Pruebas: en 8.3/8.2.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (2)**:
- v2/v2/src/main/java/com/classsiclick/v2/images/ImageService.java.
- v2/v2/src/main/java/com/classsiclick/v2/config/StaticResourcesConfig.java.

**Criterio de aceptación**: compila; URL pública mapeada.

### Fase 8.2 – Endpoint de subida (máx. 2 archivos)

**Contexto breve de la fase**: Subir imagen de clasificado por propietario.

**Recordatorio breve de la fase**:
- Objetivo: POST /api/classifieds/{id}/image con multipart image, autorización de propietario.
- Archivos permitidos: 2.
- Pruebas: sí, MockMvc.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (2)**:
- v2/v2/src/main/java/com/classsiclick/v2/controllers/ClasificadoImageController.java.
- v2/v2/src/test/java/com/classsiclick/v2/controllers/ClasificadoImageControllerTest.java.

**Criterio de aceptación**: pruebas pasan.

### Fase 8.3 – Pruebas de servicio de imágenes (máx. 1 archivo)

**Contexto breve de la fase**: Validación de tipo/tamaño y escritura.

**Recordatorio breve de la fase**:
- Objetivo: validar y escribir físico; URL generada correcta.
- Archivos permitidos: 1.
- Pruebas: sí.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (1)**:
- v2/v2/src/test/java/com/classsiclick/v2/images/ImageServiceTest.java.

**Criterio de aceptación**: pruebas pasan.

---

## Etapa 9: Excepciones y validación (Capa exceptions)

**Contexto de la capa**: Estandarizar manejo de errores y excepciones de negocio.

**Recordatorio para Cursor (de la capa)**: Respuestas uniformes con timestamp, path, mensaje, detalles.

### Fase 9.1 – Manejo global y excepciones (máx. 2 archivos)

**Contexto breve de la fase**: Unificar respuestas de error.

**Recordatorio breve de la fase**:
- Objetivo: mapear validación, autenticación/autorización y negocio.
- Archivos permitidos: 2.
- Pruebas: en 9.2.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (2)**:
- v2/v2/src/main/java/com/classsiclick/v2/exceptions/GlobalExceptionHandler.java.
- v2/v2/src/main/java/com/classsiclick/v2/exceptions/BusinessExceptions.java (p. ej., CategoriaConClasificadosException, OperacionNoPermitidaException, RecursoNoEncontradoException).

**Criterio de aceptación**: compila; errores mapeados correctamente.

### Fase 9.2 – Pruebas de errores y validación (máx. 3 archivos)

**Contexto breve de la fase**: Asegurar formatos y validaciones.

**Recordatorio breve de la fase**:
- Objetivo: verificar formatos y códigos; validar DTOs clave.
- Archivos permitidos: 3.
- Pruebas: sí.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (3)**:
- v2/v2/src/test/java/com/classsiclick/v2/exceptions/GlobalExceptionHandlerTest.java.
- v2/v2/src/test/java/com/classsiclick/v2/exceptions/BusinessExceptionsTest.java.
- v2/v2/src/test/java/com/classsiclick/v2/dto/ValidationFlowsTest.java.

**Criterio de aceptación**: pruebas pasan.

---

## Etapa 10: Documentación y Actuator

**Contexto de la capa**: Documentar API y exponer métricas básicas.

**Recordatorio para Cursor (de la capa)**: Documentar esquema de seguridad (cookie JWT como referencia) en OpenAPI.

### Fase 10.1 – OpenAPI y Actuator (máx. 2 archivos)

**Contexto breve de la fase**: Configurar springdoc y endpoints de Actuator necesarios en dev.

**Recordatorio breve de la fase**:
- Objetivo: UI/JSON disponibles; health/info expuestos.
- Archivos permitidos: 2.
- Pruebas: en 10.2.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear/editar (2)**:
- v2/v2/src/main/java/com/classsiclick/v2/config/OpenApiConfig.java (título, descripción, esquema de seguridad via cookie JWT para referencia).
- v2/v2/src/main/resources/application-dev.properties (exponer Actuator mínimos si aplica).

**Criterio de aceptación**: documentación y métricas disponibles en dev.

### Fase 10.2 – Prueba de documentación (máx. 1 archivo)

**Contexto breve de la fase**: Verificar disponibilidad de UI/JSON.

**Recordatorio breve de la fase**:
- Objetivo: endpoints de documentación responden.
- Archivos permitidos: 1.
- Pruebas: sí.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear (1)**:
- v2/v2/src/test/java/com/classsiclick/v2/config/OpenApiAvailabilityTest.java.

**Criterio de aceptación**: prueba pasa.

---

## Etapa 11: Cobertura y CI mínima

**Contexto de la capa**: Garantizar calidad con cobertura ≥80% y build verificable.

**Recordatorio para Cursor (de la capa)**: No bajar umbrales; mejorar pruebas si falla Jacoco.

### Fase 11.1 – Configuración de cobertura (máx. 1 archivo)

**Contexto breve de la fase**: Agregar Jacoco y umbrales.

**Recordatorio breve de la fase**:
- Objetivo: fallar el build si cobertura <80% líneas y branches.
- Archivos permitidos: 1.
- Pruebas: mvn clean verify debe reflejar cobertura.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a editar (1)**:
- v2/v2/pom.xml: configurar Jacoco con umbral 80% (líneas/branches) y fail on verify.

**Criterio de aceptación**: mvn clean verify falla si cobertura <80%.

### Fase 11.2 – Verificación de cobertura y build (máx. 1 archivo)

**Contexto breve de la fase**: Documentar cómo ejecutar build y revisar reporte.

**Recordatorio breve de la fase**:
- Objetivo: que cualquiera ejecute y verifique cobertura localmente.
- Archivos permitidos: 1.
- Pruebas: ejecutar mvn clean verify.
- Al finalizar: actualizar IMPLEMENTATION_NOTES.md.

**Archivos a crear/editar (1)**:
- v2/v2/HELP.md o script de CI con instrucción para ejecutar mvn clean verify y ubicar reporte de cobertura.

**Criterio de aceptación**: pipeline local/CI pasa con cobertura requerida.

---

## Notas de control
- Mantener el límite de archivos por fase. Si surge la necesidad de tocar un cuarto archivo, abrir una nueva fase adicional.
- El conteo de archivos por fase incluye los archivos de test.
- No escribir código fuera del alcance indicado por fase.
- Mantener consistencia con las normas de implementación del proyecto.
- Al finalizar cada FASE: actualizar IMPLEMENTATION_NOTES.md con: Fecha, Resumen de cambios, Decisiones, Riesgos/Pendientes, Próximos pasos.
- Al finalizar cada ETAPA: ejecutar todas las pruebas relacionadas y verificar cobertura acumulada (objetivo final ≥80%).
