# Verificación de la entrega final — 30/11/2026

| Comprobación | Resultado observado |
|---|---|
| Maven / Java 21 | 43 pruebas, 0 fallos y 0 errores |
| Angular | 18 pruebas aprobadas; compilación y publicación completadas |
| Colección final en PostgreSQL | 41 solicitudes y 55 aserciones, sin fallos, ejecutadas con Newman |
| Alta desde Angular | Administrador creó un lector y un editor; aparecieron en el listado |
| Duplicado desde Angular | HTTP 409 con mensaje de usuario ya registrado |
| Login del empleado | La nueva cuenta pudo consultar productos |
| Ruta de empleados como lector | Redirigida al inicio; opción Empleados ausente |
| Venta con el nuevo editor | Venta registrada desde Angular, total 3,50, visible en historial con su usuario |
| Reinicio del formulario | Tras el alta se limpian los campos sin mostrar errores de campos vacíos |
| Persistencia | Cuenta encontrada en PostgreSQL como LECTOR, activa y con hash BCrypt |
| Datos habituales | Conteos de productos, ventas, detalles y usuarios sin cambios durante las pruebas aisladas |
| Demo reproducible alternativa | Script ejecutado con H2 en puerto separado; servidor iniciado y ping HTTP 200 |

Las pruebas sobre PostgreSQL utilizaron un esquema de práctica independiente. Los registros completos de ejecución están en `target` y no se publican porque pueden contener tokens de laboratorio. Este resumen conserva resultados sin credenciales.

La creación de EDITOR, el inicio de sesión de ambos roles, el rechazo de ADMIN, las restricciones de permisos y la validación de contraseñas se verificaron también mediante tests de integración y la colección final. No se modificaron roles de usuarios existentes.

El script permite ejecutar la demo local; no constituye un despliegue público. La presentación y defensa técnica deben ser realizadas por el equipo siguiendo [el guion final](ENTREGA_FINAL_SEMANA_18.md).
