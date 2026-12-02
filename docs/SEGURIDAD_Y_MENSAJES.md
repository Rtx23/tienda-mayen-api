# Mensajes de usuario y señales internas

La interfaz muestra mensajes comprensibles sin prefijos HTTP ni respuestas técnicas arbitrarias. Se retiró la página de comprobaciones de la aplicación publicada. Los códigos 400, 401, 403, 404 y 409 se conservan en el protocolo y en Postman/Network; ocultarlos en el texto de la interfaz no elimina las validaciones ni cambia los permisos.

El manejador Angular usa textos conocidos por estado y una lista limitada de mensajes de negocio. No muestra literalmente excepciones, SQL, stack traces ni un `detail` arbitrario enviado por el servidor. Las validaciones de los formularios siguen visibles.

## Señales de seguridad

`SecurityAuditFilter` envuelve las solicitudes antes de Spring Security. Registra:

- `LOGIN_REJECTED`: inicio de sesión rechazado.
- `AUTH_REQUIRED`: solicitud sin autenticación válida o con token inválido.
- `ACCESS_DENIED`: operación sin permiso.
- `POSSIBLE_INJECTION`: patrón sospechoso detectado en una URL/query o en el nombre enviado al login.
- `SERVER_ERROR`: respuesta de servidor fallida.

Los eventos aparecen en la consola de Eclipse y en `logs/security.log`. Incluyen fecha, tipo, estado e identificador de solicitud. La cabecera `X-Request-Id` permite correlacionarlos. No se registran contraseñas, tokens, cuerpos, nombres de usuario ni URL suministradas por el cliente. Los archivos rotan diariamente o al alcanzar 5 MB, con historial de 7 días y límite de 50 MB. `logs/` queda excluido de Git y de entregas compartidas.

Un evento sospechoso no demuestra que una inyección haya funcionado. La detección es una heurística limitada: no inspecciona todos los campos ni todos los tipos de ataque, puede tener falsos positivos y no sustituye un WAF, rate limiting o monitoreo operativo. No envía correos ni notificaciones externas. El administrador debe revisar el registro y correlacionar los eventos.

La protección de datos se apoya en repositorios JPA y parámetros vinculados, validaciones y autorización del backend. No se construyen consultas SQL concatenando el texto de login del usuario. La prueba de un nombre de login con sintaxis SQL debe devolver 401 y dejar intactos los usuarios.

## Instalación en otro equipo

Usar `PROMPT_COMPANERO_ECLIPSE_POSTGRESQL.txt` como instrucción para el asistente de ese workspace. El prompt utiliza el PostgreSQL ya instalado y la configuración privada de ese equipo. No instalar PostgreSQL automáticamente ni copiar claves del equipo de origen.

El perfil demo se destina al laboratorio local. Estos cambios no equivalen a una auditoría de seguridad de un servidor público ni certifican que un despliegue externo sea seguro.
