[README.md](https://github.com/user-attachments/files/35255435/README.md)
# Tienda MAYEN — Sistema de gestión de productos, inventario y ventas

> **Entrega académica:** APF3 — Integración de frontend Angular con backend Spring Boot  
> **Curso:** Desarrollo Web Integrado  
> **Contexto:** proyecto académico de Ingeniería de Sistemas  
> **Estado documentado:** código y documentación contenidos en el paquete `Tienda_MAYEN_APF3_2026-11-17(3).zip`.

Tienda MAYEN es una aplicación web para administrar el catálogo de productos, consultar existencias, registrar ventas y revisar el historial de operaciones de una tienda. En el tercer avance se incorporó una interfaz desarrollada con Angular 21 y se integró con la API REST construida con Spring Boot. La persistencia relacional se realiza mediante Spring Data JPA e Hibernate, con PostgreSQL como motor previsto para la ejecución integrada y H2 para pruebas y escenarios locales.

Este README describe la arquitectura, los componentes, los flujos funcionales, los endpoints, la persistencia, la ejecución y las comprobaciones del proyecto. También incluye observaciones de auditoría sobre aspectos del código fuente que deben verificarse antes de considerar un despliegue externo.

---

## 1. Objetivo y alcance del APF3

El objetivo del APF3 es entregar una aplicación web integrada, no solamente una maqueta visual. El usuario opera desde el navegador; Angular gestiona la presentación, el estado de la interfaz y la comunicación HTTP; Spring Boot recibe las solicitudes y ejecuta los casos de uso; y los adaptadores de persistencia consultan o actualizan la base de datos.

### Funcionalidades incluidas

- Inicio de sesión y gestión de la sesión en el frontend.
- Panel de resumen con indicadores del catálogo, stock bajo, productos agotados e importes de ventas disponibles para el usuario.
- Catálogo de productos con búsqueda por nombre y filtros por disponibilidad.
- Alta, edición y eliminación de productos, sujetas a las reglas de autorización definidas en el backend.
- Validación de nombre, precio, stock, stock mínimo y fecha de vencimiento.
- Registro de ventas mediante un carrito con selección de productos y cantidades.
- Verificación de stock en la interfaz y nueva validación en el backend al confirmar la venta.
- Historial de ventas y consulta del detalle de cada operación.
- Indicadores y analítica de ventas por periodo, con evolución diaria y ranking de productos por unidades vendidas.
- Manejo de errores HTTP y mensajes orientados al usuario.
- Distribución de la compilación Angular como recursos estáticos servidos por Spring Boot.

### Fuera del alcance de este avance

El registro de gastos queda como ampliación futura y no forma parte del APF3. En el código revisado tampoco se identifica un módulo funcional de compras a proveedores ni un proceso de reposición por compras. Los indicadores de ventas representan importes de operaciones; no deben interpretarse como utilidad neta o ganancia contable.

---

## 2. Tecnologías utilizadas

| Área | Tecnología | Uso en el proyecto |
|---|---|---|
| Backend | Java 21 | Lenguaje de implementación del servidor y los casos de uso. |
| Framework backend | Spring Boot 4.1.1 | Arranque, configuración y composición de la aplicación. |
| API | Spring Web MVC | Exposición de controladores REST. |
| Persistencia | Spring Data JPA e Hibernate | Mapeo objeto-relacional y operaciones sobre entidades. |
| Validación | Jakarta Validation | Validación declarativa de solicitudes y DTO. |
| Seguridad | Spring Security y OAuth2 Resource Server | Dependencias utilizadas por el diseño de autenticación y autorización. |
| Base principal | PostgreSQL | Persistencia relacional de la ejecución integrada. |
| Base de pruebas | H2 | Pruebas aisladas e inicio local alternativo. |
| Gestión backend | Maven Wrapper | Compilación, ejecución y pruebas Java. |
| Frontend | Angular 21.2.25 | Construcción de la aplicación de navegador. |
| Lenguaje frontend | TypeScript 5.9 | Componentes, modelos, servicios y lógica de interfaz. |
| Comunicación | Angular HttpClient y RxJS | Consumo de la API REST y composición de solicitudes. |
| Estado UI | Angular Signals | Estado reactivo local y compartido de la interfaz. |
| Navegación | Angular Router | Navegación entre pantallas y protección de rutas. |
| Pruebas frontend | Node.js Test Runner | Ejecución de pruebas de servicios y utilidades Angular. |
| Herramientas de verificación | Postman y pgAdmin | Pruebas HTTP y consulta administrativa de PostgreSQL. |

Versiones y requisitos declarados por los archivos de configuración:

- JDK 21.
- Node.js `^20.19.0`, `^22.12.0` o `^24.0.0`, según `frontend/package.json`.
- npm compatible con la versión de Node instalada.
- PostgreSQL para la ejecución persistente integrada.
- Maven se obtiene mediante el wrapper incluido en el proyecto.

---

## 3. Arquitectura de software

### 3.1 Arquitectura hexagonal — Ports and Adapters

El backend conserva la arquitectura hexagonal iniciada en los avances anteriores. Su objetivo es separar las reglas y casos de uso del negocio de los mecanismos externos, como HTTP, JPA y el motor de base de datos. Los controladores no ejecutan consultas SQL directamente y los servicios de aplicación no dependen de una implementación concreta de PostgreSQL.

```mermaid
flowchart TB
    UI[Frontend Angular] --> HTTP[HTTP / JSON]
    HTTP --> IN[Adapter In: controladores REST]
    IN --> PIN[Puertos de entrada: Use Cases]
    PIN --> APP[Application Services]
    APP --> DOM[Domain: modelos y conceptos del negocio]
    APP --> POUT[Puertos de salida: repositorios]
    POUT --> OUT[Adapter Out: adaptadores JPA]
    OUT --> SPRING[Spring Data JPA / Hibernate]
    SPRING --> DB[(PostgreSQL o H2)]
```

El dominio y los puertos definen conceptos y contratos. Las implementaciones externas se conectan a esos contratos mediante adaptadores. Por ello, el caso de uso trabaja con `ProductoRepository` y `VentaRepository`, no con una conexión JDBC ni con una clase de PostgreSQL.

#### Capas y responsabilidades

| Capa | Paquete / ubicación | Responsabilidad |
|---|---|---|
| Domain | `domain/model` | Representar los conceptos del negocio, sin depender de controladores ni entidades JPA. |
| Application — puertos de entrada | `application/port/in` | Definir las operaciones que la aplicación ofrece: productos, ventas y limpieza. |
| Application — servicios | `application/service` | Ejecutar validaciones, reglas de negocio y coordinación de operaciones. |
| Application — puertos de salida | `application/port/out` | Definir los contratos que necesita la aplicación para consultar y persistir datos. |
| Adapter In | `adapter/in/web` | Traducir solicitudes HTTP a llamadas a los casos de uso y convertir resultados en respuestas HTTP. |
| Adapter Out — persistencia | `adapter/out/persistence` | Implementar los repositorios mediante entidades JPA y Spring Data. |
| Adapter Out — seguridad | `adapter/out/security` | Proveer componentes de acceso a usuarios y generación del token JWT. |

#### Principales elementos del backend

**Dominio — `domain/model`**

- `Producto.java`: representa el producto con `id`, `nombre`, `precio`, `stock`, `stockMinimo` y `fechaVencimiento`.
- `Venta.java`: record que representa una operación de venta. Incluye fecha, usuario, total y detalles. Sus records internos `Item` y `Detalle` distinguen los datos solicitados para vender de los importes y datos calculados que se guardan en el detalle.
- `LimpiezaResultado.java`: resume cuántos detalles, ventas y productos se eliminaron e indica que los usuarios se conservan.

**Puertos de entrada — `application/port/in`**

- `ProductoUseCase`: crear, listar, buscar, actualizar y eliminar productos, además de consultar stock bajo y productos sin stock.
- `VentaUseCase`: registrar una venta, listar ventas y consultar una venta por identificador.
- `LimpiezaUseCase`: ejecutar la limpieza de datos comerciales mediante una confirmación explícita.

**Servicios — `application/service`**

- `ProductoService`: valida los datos del producto y coordina las operaciones del catálogo.
- `VentaService`: valida los ítems, obtiene los productos, verifica y descuenta stock, calcula subtotales y total y registra la venta.
- `LimpiezaService`: comprueba la frase de confirmación y delega la eliminación comercial al repositorio.

**Puertos de salida — `application/port/out`**

- `ProductoRepository`, `VentaRepository` y `LimpiezaRepository` definen los contratos de acceso a datos que requiere la aplicación.

**Adaptadores de entrada — `adapter/in/web`**

- `ProductoController`: endpoints REST del catálogo.
- `VentaController`: endpoints REST para registrar y consultar ventas.
- `AuthController`: endpoint de inicio de sesión.
- `LimpiezaController`: endpoint administrativo de limpieza comercial.
- `PublicController`: endpoint público de comprobación de estado.
- `ProductoRequest`: DTO de entrada con restricciones de validación y conversión al modelo de dominio.
- `GlobalExceptionHandler` y `ErrorResponse`: normalización de errores de aplicación a respuestas HTTP.
- `H2LoginController`: pantalla de acceso a la consola H2, condicionada al perfil `consola`.

**Adaptadores de salida — `adapter/out/persistence`**

- `ProductoJpaAdapter`, `VentaJpaAdapter` y `LimpiezaJpaAdapter` implementan los puertos de salida.
- `ProductoJpaRepository`, `VentaJpaRepository` y `UsuarioJpaRepository` son interfaces Spring Data JPA.
- `ProductoEntity`, `VentaEntity`, `DetalleVentaEntity` y `UsuarioEntity` representan el mapeo relacional.
- `ProductoInMemoryRepository` permanece como implementación de referencia del APF1; no está anotado como componente Spring y el flujo persistente actual utiliza `ProductoJpaAdapter`.

### 3.2 Arquitectura del frontend Angular

El frontend se organiza en componentes standalone y separa las pantallas de los servicios y utilidades compartidas. La estructura evita que cada pantalla implemente por su cuenta la autenticación o la comunicación con la API.

```mermaid
flowchart TB
    MAIN[main.ts: bootstrap Angular] --> ROUTER[Angular Router / Hash Location]
    ROUTER --> PAGES[pages: componentes de pantalla]
    PAGES --> CORE[core: servicios, modelos y utilidades]
    CORE --> AUTH[AuthService / Guards]
    CORE --> INT[HTTP Interceptor]
    CORE --> STORE[StoreService]
    STORE --> API[API REST /api]
    INT --> API
```

#### Pantallas principales — `frontend/src/app/pages`

| Componente | Función |
|---|---|
| `LoginComponent` | Recibe usuario y contraseña, invoca el inicio de sesión y gestiona los mensajes de error. |
| `ShellComponent` | Mantiene la navegación, presenta el usuario y rol de la sesión y gestiona el cierre de sesión. |
| `DashboardComponent` | Presenta indicadores derivados de productos y ventas disponibles. |
| `ProductsComponent` | Permite buscar, filtrar, registrar, editar y solicitar la eliminación de productos según los permisos de la sesión. |
| `SaleComponent` | Construye el carrito, controla cantidades y envía la solicitud de registro de venta. |
| `HistoryComponent` | Presenta el historial, indicadores y detalle de cada venta. |
| `SalesAnalyticsComponent` | Calcula y representa la evolución de ventas y el ranking de productos. |

#### Componentes compartidos — `frontend/src/app/core`

- `models.ts`: interfaces y tipos TypeScript para `Producto`, `Venta`, `Detalle`, `Item` y `Session`.
- `auth.service.ts`: centraliza la sesión, el inicio de sesión, los roles y el cierre de sesión.
- `auth.interceptor.ts`: incorpora el encabezado Bearer en solicitudes protegidas y trata respuestas 401.
- `guards.ts`: protege la navegación según la sesión y la capacidad de vender.
- `store.service.ts`: concentra las llamadas HTTP de productos y ventas y mantiene señales compartidas para productos, ventas, carga y errores.
- `validation.ts`: aplica validaciones de producto en el cliente.
- `analytics.ts`: agrupa ventas por fecha y calcula totales y ranking de productos.
- `ui.ts`: utilidades de formato monetario, fechas, etiquetas de stock, imágenes y cálculo del carrito.

`main.ts` utiliza `bootstrapApplication`, `provideRouter` con `withHashLocation`, `provideHttpClient` con el interceptor y `provideZonelessChangeDetection`. La aplicación utiliza Angular Signals para reflejar cambios de sesión, datos y estado de pantalla.

---

## 4. Flujo de integración frontend–backend

El frontend no se conecta directamente a PostgreSQL ni contiene credenciales JDBC. Todas las operaciones de negocio se realizan mediante la API REST.

```mermaid
sequenceDiagram
    actor Usuario
    participant Angular as Angular UI
    participant HTTP as HttpClient / StoreService
    participant API as Spring REST Controller
    participant UC as Application Service
    participant DB as JPA / PostgreSQL
    Usuario->>Angular: Ejecuta una acción en pantalla
    Angular->>HTTP: Solicita operación con datos JSON
    HTTP->>API: HTTP /api/... (Authorization si aplica)
    API->>UC: Invoca el puerto de entrada
    UC->>DB: Usa el puerto de salida y el adaptador JPA
    DB-->>UC: Devuelve entidades / resultados
    UC-->>API: Devuelve modelo de dominio
    API-->>HTTP: Respuesta HTTP + JSON
    HTTP-->>Angular: Actualiza señales y vista
```

La integración utiliza rutas relativas, como `/api/productos` y `/api/ventas`. Esto permite que el mismo código frontend funcione en el servidor de desarrollo Angular y en la versión compilada servida por Spring Boot.

### Rutas de navegación Angular

| Ruta con hash | Pantalla | Control de navegación declarado |
|---|---|---|
| `/#/login` | Inicio de sesión | Pública en el router del frontend. |
| `/#/inicio` | Resumen del negocio | Requiere sesión mediante `authGuard`. |
| `/#/productos` | Catálogo | Requiere sesión mediante `authGuard`. |
| `/#/nueva-venta` | Registro de venta | Requiere sesión con capacidad de venta mediante `salesGuard`. |
| `/#/ventas` | Historial de ventas | Requiere sesión con capacidad de venta mediante `salesGuard`. |

Los guards controlan la navegación y la visibilidad de opciones desde Angular. No sustituyen la autorización del servidor: las reglas definitivas deben comprobarse en el backend para que manipular el navegador no permita ejecutar operaciones no autorizadas.

---

## 5. API REST

La API se expone bajo el prefijo `/api`. En desarrollo local, la URL base habitual es `http://localhost:8080`.

| Método | Endpoint | Operación | Respuesta esperada / observación |
|---|---|---|---|
| `POST` | `/api/auth/login` | Autenticar usuario y solicitar token | `200 OK` con respuesta de token si la autenticación es válida. |
| `GET` | `/api/public/ping` | Comprobar disponibilidad de la aplicación | `200 OK` con estado y nombre de aplicación. |
| `GET` | `/api/productos` | Listar productos | `200 OK`. |
| `POST` | `/api/productos` | Crear producto | `201 Created` con `Location` del recurso. |
| `GET` | `/api/productos/{id}` | Consultar producto por ID | `200 OK` o `404 Not Found`. |
| `PUT` | `/api/productos/{id}` | Actualizar producto | `200 OK` o error de validación / inexistencia. |
| `DELETE` | `/api/productos/{id}` | Eliminar producto | `204 No Content`; puede existir conflicto si hay ventas asociadas. |
| `GET` | `/api/productos/stock-bajo` | Consultar stock menor o igual al mínimo | `200 OK`. |
| `GET` | `/api/productos/sin-stock` | Consultar productos con stock igual a cero | `200 OK`. |
| `POST` | `/api/ventas` | Registrar una venta y sus ítems | `201 Created`; puede devolver `409 Conflict` si el stock es insuficiente. |
| `GET` | `/api/ventas` | Listar historial de ventas | `200 OK`. |
| `GET` | `/api/ventas/{id}` | Consultar detalle de una venta | `200 OK` o `404 Not Found`. |
| `DELETE` | `/api/admin/datos-comerciales` | Eliminar detalles, ventas y productos | Exige el encabezado `X-Confirmar-Eliminacion` con la frase de confirmación exacta. Es una operación destructiva. |

### Ejemplo de solicitud para registrar un producto

```http
POST /api/productos
Content-Type: application/json
```

```json
{
  "nombre": "Arroz Costeño 1 kg",
  "precio": 5.50,
  "stock": 40,
  "stockMinimo": 8,
  "fechaVencimiento": "2027-12-15"
}
```

El identificador lo asigna la base de datos. El frontend no envía el ID para crear un producto.

### Ejemplo de solicitud para registrar una venta

```http
POST /api/ventas
Content-Type: application/json
Authorization: Bearer <token>
```

```json
{
  "items": [
    { "productoId": 1, "cantidad": 2 },
    { "productoId": 4, "cantidad": 1 }
  ]
}
```

El cliente envía identificadores y cantidades. El backend recupera los precios vigentes desde su repositorio, calcula los importes y descuenta el stock; no confía en un total monetario calculado por el navegador.

---

## 6. Reglas de negocio y consistencia de inventario

### Productos

La capa de aplicación valida que el producto exista, que el nombre esté informado y no exceda 120 caracteres, que el precio sea finito y positivo con máximo dos decimales, que el stock y el stock mínimo no sean negativos y que la fecha de vencimiento esté definida. `ProductoRequest` aplica además restricciones declarativas al cuerpo HTTP.

Las consultas de inventario se implementan en `ProductoJpaRepository` mediante JPQL:

- `buscarStockBajo`: `stock <= stockMinimo`.
- `buscarSinStock`: `stock = 0`.

### Registro transaccional de ventas

`VentaService.registrar` concentra el proceso de venta en una transacción:

1. Verifica que exista entre 1 y 100 ítems.
2. Comprueba que cada ítem tenga un identificador válido y una cantidad positiva.
3. Rechaza que un mismo producto aparezca repetido en la misma solicitud.
4. Ordena los ítems por identificador de producto para mantener un orden consistente al adquirir bloqueos.
5. Recupera cada producto mediante `buscarPorIdParaActualizar`.
6. El adaptador JPA utiliza `PESSIMISTIC_WRITE` en `ProductoJpaRepository.bloquearPorId` para bloquear la fila del producto durante la operación.
7. Comprueba que el stock sea suficiente.
8. Calcula el precio unitario, subtotal y total usando `BigDecimal` en la lógica de venta.
9. Actualiza las existencias y guarda la venta con todos sus detalles.
10. Si ocurre una excepción de negocio o de persistencia antes de completar la transacción, el rollback evita conservar una venta parcial o descuentos parciales.

El detalle conserva el nombre del producto y el precio unitario de la operación, además de la referencia al producto. Esto mantiene los datos históricos de la venta aunque posteriormente se edite el catálogo.

La relación entre una venta y sus detalles se configura con `@OneToMany` y `cascade = CascadeType.ALL`; cada detalle referencia la venta y el producto mediante `@ManyToOne`. La base de datos también impide eliminar un producto que siga referenciado por detalles de venta, y el manejador global traduce esa violación de integridad a un conflicto HTTP.

---

## 7. Modelo de datos relacional

El modelo persistente utiliza cuatro entidades principales:

| Tabla | Campos relevantes | Relación / finalidad |
|---|---|---|
| `productos` | `id`, `nombre`, `precio`, `stock`, `stock_minimo`, `fecha_vencimiento` | Catálogo e inventario. |
| `ventas` | `id`, `fecha`, `usuario`, `total` | Cabecera de cada operación de venta. |
| `detalles_venta` | `id`, `venta_id`, `producto_id`, `nombre_producto`, `cantidad`, `precio_unitario`, `subtotal` | Líneas de cada venta y datos históricos del producto vendido. |
| `usuarios` | `id`, `username`, `password_hash`, `rol`, `enabled` | Identidad, hash de contraseña, rol y estado habilitado. |

Relaciones principales:

- Una venta contiene varios detalles.
- Cada detalle pertenece a una venta.
- Cada detalle referencia un producto.
- Un producto puede estar relacionado con varios detalles históricos.
- La limpieza comercial elimina detalles, ventas y productos; conserva la tabla de usuarios.

`ProductoEntity.precio` se persiste como `BigDecimal` con precisión 12 y escala 2. `VentaEntity.total` y los importes del detalle también utilizan `BigDecimal`. El modelo de dominio `Producto`, sin embargo, declara actualmente `precio` como `double`; esta diferencia se registra como una mejora técnica recomendada para mantener precisión decimal de extremo a extremo.

### Persistencia y perfiles

- Perfil `postgres`: utiliza el driver PostgreSQL y la base indicada por `DB_URL`.
- Perfil `demo`: define valores para el entorno local de laboratorio, incluida una clave JWT de demostración y propiedades de contraseñas.
- Perfil por defecto: usa H2 en archivo local según `application.properties`.
- Perfil `consola`: habilita la consola H2 para laboratorio local y solo debe utilizarse en un entorno controlado.

La configuración utiliza `spring.jpa.hibernate.ddl-auto=update`. Esto permite crear o actualizar tablas durante el desarrollo, pero no sustituye un sistema de migraciones controladas. Para un entorno productivo se recomienda incorporar Flyway o Liquibase, revisar el esquema y retirar la actualización automática.

---

## 8. Autenticación, sesión y autorización

### Flujo previsto en la aplicación

El código del frontend implementa un flujo de sesión basado en JWT:

1. `LoginComponent` envía usuario y contraseña mediante `POST /api/auth/login`.
2. `AuthService` recibe la respuesta, valida la presencia de `accessToken` y roles, calcula la expiración local y guarda la sesión en `sessionStorage`.
3. La contraseña no se guarda en `sessionStorage`.
4. `authInterceptor` agrega `Authorization: Bearer <token>` a las solicitudes protegidas `/api/`, excepto al propio login.
5. Si el token venció localmente o una petición autenticada devuelve `401`, el servicio limpia la sesión y redirige al login.
6. `authGuard` protege las rutas que requieren sesión y `salesGuard` limita las pantallas de ventas.

`TokenService` contiene la lógica para generar un JWT firmado con HS256. El token incluye emisor, usuario como subject, instante de emisión, expiración y lista de roles. El tiempo de vida predeterminado declarado por el proyecto es de 3600 segundos.

### Matriz de permisos definida en el código

| Rol | Permisos planteados |
|---|---|
| `LECTOR` | Consultar el resumen, productos y existencias. No debe crear, editar, eliminar productos ni registrar ventas. |
| `EDITOR` | Consultar productos, crear y editar productos, registrar ventas y consultar el historial. |
| `ADMIN` | Funciones del EDITOR y eliminación de productos permitidos; además, operación administrativa de limpieza comercial. |

Las restricciones aparecen como anotaciones `@PreAuthorize` en los servicios y como reglas de visibilidad / navegación en Angular. **La activación y validación efectiva de estas reglas en el servidor debe revisarse conforme a la nota de auditoría de la sección 13.** No se debe considerar que ocultar un botón o proteger una ruta Angular equivale a seguridad de backend.

---

## 9. Validación y manejo de errores HTTP

La validación se realiza en más de una capa:

- En Angular, `productErrors` valida el formulario antes de enviar datos. El carrito verifica cantidades positivas y que no excedan el stock conocido por la interfaz.
- En Spring, `ProductoRequest` y `VentaController` aplican Jakarta Validation a los cuerpos HTTP.
- En los servicios, se repiten las reglas críticas y se consulta el stock actual desde la base de datos. La validación de interfaz no se considera suficiente para confirmar una operación.

`GlobalExceptionHandler` centraliza errores con `ErrorResponse`, que incluye fecha, estado HTTP, descripción y mensaje.

| Código / situación | Significado en la aplicación |
|---|---|
| `400 Bad Request` | JSON inválido, campos requeridos ausentes o reglas de validación incumplidas. |
| `401 Unauthorized` | Credenciales inválidas o solicitud sin autenticación válida, según el flujo de seguridad. |
| `403 Forbidden` | Usuario autenticado sin permiso para la operación, cuando la autorización del servidor está activa. |
| `404 Not Found` | Producto o venta inexistente. |
| `409 Conflict` | Stock insuficiente, conflicto de concurrencia o violación de integridad, por ejemplo eliminar un producto asociado a una venta. |
| Estado de red `0` en Angular | El navegador no pudo establecer comunicación con el servidor. |

El interceptor traduce estos estados a mensajes comprensibles para el usuario, conservando el mensaje del backend cuando está disponible.

---

## 10. Dashboard y analítica

El dashboard y los reportes se calculan a partir de los productos y ventas recuperados por la API. No se introducen valores estáticos como fuente principal de los indicadores.

- Indicadores de inventario: número de productos, unidades disponibles, stock bajo y productos agotados.
- Valor referencial del inventario: suma de precio por stock actual; es una valorización referencial del stock, no una cifra contable auditada.
- Ventas: importes acumulados y evolución diaria.
- Periodos de analítica: 7 o 30 días.
- Ranking: hasta cinco productos ordenados por unidades vendidas, con su importe asociado.
- Días sin ventas: se representan con valor cero para mantener una serie diaria continua.
- Redondeo de agregaciones: los importes se convierten y acumulan en centavos para evitar acumulaciones innecesarias de fracciones binarias.
- Calendario: la agrupación usa fechas locales y es coherente con el uso de `LocalDateTime` en la API.

Los totales corresponden a ingresos brutos de ventas registradas. No descuentan costos, gastos, impuestos ni devoluciones y, por tanto, no representan utilidad neta.

---

## 11. Pruebas y evidencia técnica

### Pruebas del backend

Los archivos de prueba incluidos cubren distintos niveles:

- `ProductoServiceTest`: reglas y casos del servicio de productos.
- `ProductoControllerTest`: respuestas HTTP del controlador de productos mediante MockMvc.
- `APF2IntegrationTest`: flujo de API, persistencia, autenticación y permisos esperados, validaciones, ventas, rollback, concurrencia y CORS.
- `LimpiezaIntegrationTest`: limpieza de datos comerciales, validación de confirmación y conservación de usuarios.
- `InterfazWebTest`: disponibilidad de recursos estáticos Angular y comprobación de acceso a endpoints API.
- `H2ConsoleSecurityTest`: escenarios de acceso a la consola H2.
- `GestionApplicationTests`: carga del contexto de Spring Boot.

Las pruebas de integración declaran una base H2 aislada en `src/test/resources/application.properties`, de manera que los casos automatizados no necesitan utilizar la base comercial PostgreSQL.

### Pruebas del frontend

`frontend/tests/core.test.mjs` utiliza el ejecutor nativo de pruebas de Node.js. El script `frontend/scripts/preparar-tests.mjs` transpila los archivos TypeScript de `core` para el entorno de pruebas. Los casos cubren inicio y cierre de sesión, almacenamiento de sesión sin contraseña, control de roles, guards, interceptor, respuestas 401, carga de datos por rol, aislamiento de respuestas pendientes entre sesiones, carrito, utilidades visuales, validaciones, analítica y mensajes de error.

### Registro de verificación incluido en APF3

El archivo `APF3.md` del paquete registra una verificación del **17 de noviembre de 2026** con **37 pruebas Java y 14 pruebas frontend** reportadas como correctas, además de compilación Angular y empaquetado Maven. También documenta una revisión funcional en navegador con login, validaciones, operaciones CRUD, carrito, registro de ventas, detalle, stock resultante, gráficos y permisos.

Este dato se conserva como resultado histórico reportado por la documentación del proyecto. No constituye una certificación de producción ni reemplaza la ejecución de las pruebas sobre el commit que se publique.

---

## 12. Instalación y ejecución local

Las instrucciones siguientes asumen que la raíz del proyecto backend es la carpeta que contiene `pom.xml`, denominada `gestion` en el ZIP distribuido.

### 12.1 Preparar PostgreSQL

1. Instalar JDK 21 y PostgreSQL.
2. Iniciar el servicio de PostgreSQL.
3. Crear la base vacía con el nombre utilizado por defecto en el perfil:

```sql
CREATE DATABASE tienda_mayenm;
```

4. Desde PowerShell, ubicarse en la carpeta `gestion` y definir las credenciales locales:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/tienda_mayenm'
$env:DB_USER = 'postgres'
$env:DB_PASSWORD = 'TU_CONTRASENA_LOCAL'
```

5. Ejecutar la aplicación con los perfiles de laboratorio y PostgreSQL:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo,postgres"
```

6. Cuando Spring Boot indique que la aplicación inició correctamente, abrir:

```text
http://localhost:8080/
```

La base debe existir antes del arranque. Hibernate puede crear o actualizar tablas por la configuración `ddl-auto=update`, pero no crea la base PostgreSQL. Los registros que existan en H2 no se migran automáticamente a PostgreSQL.

Como alternativa local, el proyecto incluye `config/postgres-local.properties.example`. Puede copiarse como `config/postgres-local.properties` y modificarse en el equipo. El archivo real está excluido por `.gitignore`; no se deben versionar contraseñas.

> **Importante sobre los usuarios:** los archivos de configuración y documentación contienen parámetros y ejemplos de credenciales de laboratorio. La auditoría del código fuente incluida en la sección 13 observa que no se encontró una clase de inicialización que cree esos usuarios. Antes de depender de cuentas de demostración, verificar y completar el aprovisionamiento de usuarios y la configuración de autenticación.

### 12.2 Ejecutar el frontend en modo desarrollo

Requiere Node.js en una versión admitida por `frontend/package.json`.

Desde la carpeta `gestion/frontend`:

```powershell
npm ci
npm start
```

Abrir `http://localhost:4200/` y mantener Spring Boot activo en `http://localhost:8080`. El archivo `proxy.conf.json` reenvía las solicitudes `/api` al backend.

### 12.3 Compilar y publicar Angular dentro de Spring Boot

Desde `gestion/frontend`:

```powershell
npm ci
npm test
npm run publish
```

`npm run publish` ejecuta la compilación de Angular y el script `scripts/publicar.mjs`, que copia los bundles y recursos gráficos a `gestion/src/main/resources/static`. Reiniciar Spring Boot y abrir `http://localhost:8080/`.

La distribución incluida en el ZIP ya contiene recursos estáticos Angular compilados. Para visualizar esa versión integrada no es necesario iniciar un segundo servidor Node; Node sí es necesario para modificar, probar o recompilar el frontend.

### 12.4 Ejecutar pruebas y empaquetar el backend

Desde la carpeta `gestion`:

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

El artefacto se genera en `target/gestion-0.0.1-SNAPSHOT.jar`. Para ejecutarlo con PostgreSQL, definir previamente `DB_URL`, `DB_USER` y `DB_PASSWORD` y activar los perfiles correspondientes.

En Linux/macOS, si el permiso de ejecución del wrapper no está presente en el checkout:

```bash
chmod +x mvnw
./mvnw test
./mvnw package
```

---

## 13. Observaciones de auditoría del paquete fuente

Esta sección distingue las capacidades descritas en la documentación de los elementos que se encontraron efectivamente en el código del ZIP. Se incluye para mantener la trazabilidad técnica del repositorio y evitar presentar como comprobado algo que el paquete fuente no permite verificar.

### 13.1 Configuración de Spring Security pendiente de verificar / completar

Se encontraron `AuthController`, `TokenService`, `UsuarioDetailsService`, `UsuarioEntity`, `UsuarioJpaRepository` y anotaciones `@PreAuthorize` en los servicios. También están declaradas las dependencias `spring-boot-starter-security` y `spring-boot-starter-oauth2-resource-server`.

Sin embargo, en el árbol de código fuente del paquete auditado no se encontró una clase explícita que configure `SecurityFilterChain`, `JwtDecoder`, `JwtEncoder`, `AuthenticationManager`, `PasswordEncoder` ni `@EnableMethodSecurity`. Por ello, las anotaciones de autorización y la aceptación del JWT no deben considerarse verificadas únicamente por su presencia en los servicios o por los guards de Angular. Antes de publicar como versión funcional o desplegar externamente, se debe incorporar o recuperar esa configuración y volver a ejecutar las pruebas de autenticación, emisión y validación de JWT, expiración, roles, CORS y rutas protegidas.

### 13.2 Aprovisionamiento de usuarios

`application-demo.properties` declara propiedades `app.bootstrap.*`, pero en el código Java revisado no se encontró un `CommandLineRunner`, `ApplicationRunner` o componente equivalente que consuma esas propiedades y cree las cuentas. `UsuarioDetailsService` consulta usuarios existentes en `usuarios`; no realiza el alta inicial. Se debe verificar cómo se crean los usuarios y cómo se calcula `password_hash` antes de depender de las credenciales de laboratorio mencionadas en los documentos auxiliares.

### 13.3 Perfiles y motor de base de datos

El perfil PostgreSQL es el perfil relacional documentado y cuenta con el driver declarado en `pom.xml`. También existe un archivo `application-mysql.properties`, pero el `pom.xml` auditado no declara el conector JDBC de MySQL; por tanto, MySQL no se presenta aquí como una opción actualmente comprobada.

El perfil PostgreSQL tiene `spring.jpa.show-sql=true` y `ddl-auto=update`. Para una instalación real conviene desactivar el SQL detallado, configurar una cuenta de base de datos con privilegios mínimos, utilizar secretos externos y gestionar el esquema con migraciones versionadas.

### 13.4 Precisión monetaria

Las entidades JPA y las operaciones de venta emplean `BigDecimal`, mientras que el atributo `precio` de `domain/model/Producto.java` es `double`. Como mejora de diseño, se recomienda unificar el tipo monetario del dominio en `BigDecimal` para eliminar conversiones binarias y conservar precisión desde la entrada hasta la persistencia.

### 13.5 Reproducción de las pruebas durante esta auditoría

El paquete incluye los tests y los comandos de ejecución. Durante la elaboración de este README no se pudo volver a ejecutar Maven en el entorno de auditoría porque el wrapper no pudo descargar la distribución Maven 3.9.16 desde Maven Central. Por ese motivo, los resultados 37/14 se identifican como el registro reportado por `APF3.md`, no como una ejecución independiente realizada durante esta revisión.

---

## 14. Estructura del repositorio

```text
gestion/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── APF3.md
├── README.md
├── INTERFAZ_WEB.md
├── CONEXION_POSTGRESQL.md
├── config/
│   └── postgres-local.properties.example
├── database/
│   ├── crear_base_mysql.sql
│   ├── limpiar_demo_apf2_h2.sql
│   └── verificar_datos.sql
├── postman/
│   ├── Tienda_MAYEN_APF2.postman_collection.json
│   ├── Tienda_MAYEN_Datos.postman_collection.json
│   ├── Tienda_MAYEN_Limpieza.postman_collection.json
│   ├── Tienda_MAYEN_Limpieza_v2.postman_collection.json
│   └── guías y archivos de datos
├── frontend/
│   ├── package.json
│   ├── package-lock.json
│   ├── angular.json
│   ├── proxy.conf.json
│   ├── scripts/
│   │   ├── preparar-tests.mjs
│   │   └── publicar.mjs
│   ├── tests/
│   │   └── core.test.mjs
│   └── src/app/
│       ├── app.routes.ts
│       ├── core/
│       └── pages/
└── src/
    ├── main/java/com/tienda/gestion/
    │   ├── domain/model/
    │   ├── application/
    │   │   ├── exception/
    │   │   ├── port/in/
    │   │   ├── port/out/
    │   │   └── service/
    │   └── adapter/
    │       ├── in/web/
    │       └── out/
    │           ├── persistence/
    │           └── security/
    ├── main/resources/
    │   ├── application*.properties
    │   └── static/                 # Aplicación Angular compilada
    └── test/
        ├── java/com/tienda/gestion/
        └── resources/
```

---

## 15. Documentación y colecciones complementarias

- `APF3.md`: checklist, descripción del frontend, integración, verificación y registro del tercer avance.
- `INTERFAZ_WEB.md`: componentes, pantallas, ejecución y publicación de Angular.
- `CONEXION_POSTGRESQL.md`: configuración del perfil PostgreSQL y diagnóstico de conexión.
- `README_APF2.md`: documentación del backend y del avance anterior.
- `frontend/README.md`: instrucciones específicas del frontend.
- `postman/`: colecciones para probar la API y cargar o limpiar datos de laboratorio.
- `config/postgres-local.properties.example`: plantilla de configuración local sin contraseña real.

Las colecciones de limpieza eliminan datos comerciales. Deben utilizarse únicamente en bases de prueba y después de revisar sus solicitudes; no deben ejecutarse sobre una base con información que se quiera conservar.

---

## 16. Consideraciones para una futura puesta en producción

Este proyecto corresponde a una entrega académica y requiere una revisión adicional antes de exponerse a Internet. Como mínimo:

1. Completar y verificar la configuración de Spring Security, JWT y autorización por método.
2. Implementar un mecanismo reproducible y seguro de alta inicial de usuarios, con codificación de contraseñas mediante un `PasswordEncoder` correctamente configurado.
3. Sustituir las claves y credenciales de laboratorio por secretos administrados fuera del repositorio.
4. Utilizar un usuario PostgreSQL dedicado con privilegios mínimos y una contraseña robusta.
5. Desactivar el perfil `demo`, la consola H2 y el SQL detallado en un entorno externo.
6. Sustituir `ddl-auto=update` por migraciones versionadas y controladas.
7. Unificar los tipos monetarios del dominio con `BigDecimal`.
8. Añadir despliegue controlado, HTTPS, política de copias de seguridad, observabilidad y gestión de errores operativos.
9. Ejecutar nuevamente las pruebas y validar los flujos completos en el entorno de destino.

---

## 17. Equipo y contexto académico

Proyecto desarrollado para el curso **Desarrollo Web Integrado** de la Escuela Profesional de Ingeniería de Sistemas e Informática, Facultad de Ingeniería, Universidad Tecnológica del Perú — sede / contexto Arequipa, Perú, 2026.

El sistema utiliza como caso de estudio la gestión operativa de la Tienda MAYEN. El APF3 consolida la interfaz de usuario con el backend y la persistencia desarrollados previamente, manteniendo la separación de responsabilidades mediante arquitectura hexagonal.

