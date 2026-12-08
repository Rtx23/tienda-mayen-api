
# Tienda MAYEN — entrega final, semana 18

Aplicación para gestionar productos, inventario, ventas y empleados. El mismo proyecto evoluciona desde APF1 hasta la entrega final: Angular consume la API Spring Boot y los datos se guardan mediante JPA/Hibernate en PostgreSQL.

## Inicio rápido

Requisitos: Java 21, PostgreSQL y acceso a Internet para descargar Maven/dependencias en el primer arranque. Node 24 solo es necesario para modificar o recompilar Angular; la interfaz compilada ya está incluida.

1. Crear una base local `tienda_mayenm` en PostgreSQL si no existe.
2. Copiar `config/postgres-local.properties.example` como `config/postgres-local.properties` y ajustar la conexión del equipo. El archivo privado está excluido de Git.
3. Desde la carpeta con `pom.xml`, ejecutar:

```powershell
.\scripts\demo-final.ps1
```

Abrir http://localhost:8080/. El script prueba, empaqueta e inicia Java. Otra opción es `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo,postgres"`.

Para Eclipse, importación Maven y configuración detallada: [instalación del equipo](docs/INSTALACION_EQUIPO.md). Para reconstruir también Angular: `.\scripts\demo-final.ps1 -RebuildFrontend`. Si PostgreSQL no está disponible: `.\scripts\demo-final.ps1 -Database h2 -Port 8081` crea una base de laboratorio distinta, sin representar una prueba de PostgreSQL.

## Cuentas y permisos

| Cuenta demo | Contraseña demo | Función |
|---|---|---|
| admin | admin123 | Productos, ventas y creación de empleados |
| editor | editor123 | Crear/editar productos y registrar/consultar ventas |
| lector | lector123 | Consultar productos |

Son cuentas de laboratorio del perfil `demo`, no credenciales para un despliegue público. ADMIN puede crear cuentas individuales EDITOR o LECTOR en **Empleados**. Los nuevos empleados pueden iniciar sesión inmediatamente. No se permite crear otros administradores desde esta función.

## Arquitectura y estructura

```text
frontend/src/app/pages       Pantallas Angular
frontend/src/app/core        Servicios HTTP, modelos, validaciones, JWT y guards
src/main/java/com/tienda/gestion/
  domain/model              Modelos del negocio
  application/port/in       Casos de uso
  application/port/out      Contratos de persistencia
  application/service       Reglas y transacciones
  adapter/in/web            API y respuestas de error
  adapter/out/persistence   Entidades y adaptadores JPA
  adapter/out/security      Autenticación y tokens
  config                    Permisos, CORS y cuentas de laboratorio
src/main/resources/static   Angular compilado e imágenes locales
src/test                    Pruebas Java con H2 aislada
postman                     Colecciones de integración
scripts                     Herramientas de ejecución
```

Ejemplo: EmpleadosComponent → EmployeesService → EmpleadoController → EmpleadoService → EmpleadoRepository → EmpleadoJpaAdapter → PostgreSQL. La contraseña se transforma mediante BCrypt antes de guardarse y no se devuelve en el listado. Los permisos se verifican tanto en Angular como en Java.

## Casos de uso y alcance

- CRUD de productos, consulta por ID y control de existencias.
- Venta transaccional con detalle, total y descuento de stock; se rechaza stock insuficiente.
- Historial, indicadores y gráficos de ingresos por ventas.
- Creación/listado de empleados con roles limitados; usuario duplicado devuelve 409.
- Login JWT, navegación protegida y mensajes comprensibles para el usuario.

No incluye gastos, utilidad neta, modificación posterior de roles ni recuperación de contraseñas. La demo reproducible es local; no se afirma que exista un despliegue público.

## Pruebas y Postman

```powershell
.\mvnw.cmd test
cd frontend
npm ci
npm test
npm run publish
```

Después de publicar Angular, reiniciar Java. Las pruebas Maven usan H2 aislada y no la base comercial PostgreSQL. La evidencia contra PostgreSQL debe demostrarse adicionalmente desde el navegador.

Importar `postman/Tienda_MAYEN_Final.postman_collection.json`, configurar `baseUrl` y ejecutar en orden sobre una base de práctica. Incluye pruebas positivas y negativas, productos, ventas, JWT y alta de empleados. Las variables de tokens se completan al hacer login; no exportarlas con valores reales.

## Instalación para tu compañero

Pega [este prompt](PROMPT_COMPANERO_ECLIPSE_POSTGRESQL.txt) en su asistente con el proyecto abierto en su workspace. Usa su PostgreSQL existente y configura Eclipse sin copiar contraseñas de otro equipo.

Consulta [mensajes y auditoría de seguridad](docs/SEGURIDAD_Y_MENSAJES.md). Los eventos internos están en `logs/security.log`, excluido de Git.

## Documentación de la entrega

- [Checklist final, alcance y guion de defensa](docs/ENTREGA_FINAL_SEMANA_18.md)
- [Matriz de endpoints](docs/ENDPOINTS_FINAL.md)
- [Resultados de verificación del 30/11/2026](docs/VERIFICACION_FINAL_2026-11-30.md)
- [Verificación previa a publicación del 01/12/2026](docs/VERIFICACION_PUBLICACION_2026-12-01.md)
- [Revisión histórica APF3 del equipo](docs/README_APF3_REVISION_EQUIPO.md): conserva el aporte del 22/11; sus observaciones corresponden a esa versión, no a la entrega final.
- [Instalación y Eclipse](docs/INSTALACION_EQUIPO.md)
- [Errores frecuentes](docs/SOLUCION_PROBLEMAS.md)
- [Interfaz y recursos visuales](INTERFAZ_WEB.md)
- Evolución: [APF1](README_Tienda_MAYEN_APF1.md), [APF2](README_APF2.md), [APF3](APF3.md).

## Decisiones técnicas

JPA/Hibernate separa el acceso SQL de los casos de uso. PostgreSQL conserva los datos entre reinicios; H2 permite pruebas aisladas. JWT autentica cada solicitud protegida; los guards no sustituyen las comprobaciones del servidor. Las ventas usan transacciones para mantener coherencia entre venta, detalle y stock. Las imágenes son locales y Angular se sirve desde Java para simplificar la demo con un solo puerto.

No versionar contraseñas privadas, datos locales ni tokens. Mantener el historial del mismo repositorio para mostrar la evolución del proyecto.
