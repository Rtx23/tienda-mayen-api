# Entrega final — Semana 18

## Requisitos y evidencias

Fuente: checklist de proyecto integrador compartido por el equipo, apartado «PROY — Semana 18: Integración, calidad y despliegue». El checklist permite despliegue **o demo reproducible** según la infraestructura disponible. Esta entrega prepara una demo local reproducible, no afirma tener alojamiento público.

| Requisito | Implementación / entrega | Cómo demostrar |
|---|---|---|
| Backend completo | Spring Boot, PostgreSQL, JPA, JWT y roles | Login, consulta persistente y permisos de la API |
| Frontend integrado | Angular en `frontend`; compilación en recursos estáticos | Navegación, catálogo, ventas, gráficos y empleados |
| Casos de uso completos | CRUD de productos, venta transaccional, consulta y alta de empleados | Crear producto, vender, comprobar stock, crear empleado y entrar con su cuenta |
| Pruebas y Postman actualizados | Tests Java/Angular y colección `Tienda_MAYEN_Final.postman_collection.json` | Ejecutar tests y colección en base de práctica |
| Errores coherentes | Formularios y mensajes HTTP; duplicados de empleado devuelven 409 | Usuario repetido, datos inválidos, permisos y consulta de ID inexistente |
| Demo reproducible | `scripts/demo-final.ps1`, Maven Wrapper y Angular compilado | Seguir instrucciones desde una copia limpia |
| README final | README actual, arquitectura, endpoints y guías | Explicar decisiones y requisitos de ejecución |
| Presentación final | Guion que sigue y mapa de clases | El equipo debe realizar la defensa; no es una actividad que sustituya una prueba automatizada |

## Guion de defensa (12–15 minutos)

1. **Problema y alcance:** Tienda MAYEN administra productos, existencias, ventas y acceso de empleados. Gastos y ganancias netas quedan fuera del alcance actual.
2. **Arquitectura:** Angular → API → casos de uso/servicios → puertos de persistencia → adaptadores JPA → PostgreSQL. Mostrar `EmpleadoController`, `EmpleadoService`, `EmpleadoRepository` y `EmpleadoJpaAdapter` como ejemplo de responsabilidades separadas.
3. **Acceso:** entrar como administrador; mostrar validación y rechazo de un login incorrecto. No mostrar tokens ni contraseñas en capturas.
4. **Productos:** crear uno con stock 20 y precio 9,20, editarlo y consultar por su ID. Eliminar únicamente otro producto temporal sin ventas.
5. **Venta:** vender 3 unidades; comprobar total 27,60, detalle e inventario final 17. Consultar la persistencia en la base configurada. Usar los IDs reales, no números memorizados.
6. **Empleados:** crear una cuenta EDITOR y otra LECTOR desde la opción Empleados. Mostrar el rechazo de un nombre repetido (409). Cerrar sesión e iniciar con cada cuenta; comprobar sus permisos. No se permite crear ADMIN desde esta función.
7. **Errores:** mostrar mensajes comprensibles con un ID inexistente, login incorrecto o nombre de empleado repetido. Los códigos se verifican en Network/Postman, no se imprimen en la interfaz. La pantalla técnica de comprobaciones fue retirada de la versión publicada.
8. **Calidad:** mostrar los resultados de pruebas, la colección Postman y el comando de demo reproducible. Los tests usan H2 aislada; distinguirlos de las evidencias sobre PostgreSQL.
9. **Decisiones:** JWT para solicitudes protegidas, BCrypt para hashes, transacciones en ventas, roles aplicados también en servidor. Los gráficos representan ingresos, no utilidad neta.

## Gestión de empleados

Solo ADMIN puede listar o crear empleados. El alta acepta usuario de 3–60 caracteres (minúsculas, números, punto, guion y guion bajo), contraseña de al menos 8 caracteres y hasta 72 bytes UTF-8, y rol EDITOR o LECTOR. Los usuarios existentes se conservan.

La respuesta expone `id`, `username`, `rol` y `enabled`; nunca expone contraseña ni hash. Un nombre duplicado devuelve 409. El empleado puede iniciar sesión inmediatamente con su contraseña asignada. El listado no incluye administradores.

Esta función no incluye cambio de rol posterior, recuperación de contraseña ni baja de empleados. No se cambia silenciosamente una cuenta existente al intentar registrarla de nuevo.

## Demo reproducible

En Windows con Java 21, PostgreSQL y conexión local configurada según [INSTALACION_EQUIPO.md](INSTALACION_EQUIPO.md):

```powershell
.\scripts\demo-final.ps1
```

El script ejecuta pruebas Java, empaqueta e inicia el servidor. Para reconstruir Angular desde sus fuentes (requiere Node 24 e Internet en la instalación):

```powershell
.\scripts\demo-final.ps1 -RebuildFrontend
```

Si no se dispone de PostgreSQL, una alternativa de laboratorio con H2 persistente separada es:

```powershell
.\scripts\demo-final.ps1 -Database h2 -Port 8081
```

Esa alternativa no demuestra por sí sola PostgreSQL. Las cuentas demo son `admin/admin123`, `editor/editor123`, `lector/lector123`; no usar ese perfil para un servidor público. Un empleado creado en una base no aparece automáticamente en otra.

## Evidencias y continuidad

Mantener capturas de creación de empleado, login con el empleado, permisos, venta y persistencia sin secretos. Registrar fecha, base y resultado real de cada prueba. Conservar el mismo repositorio y la evolución APF1 → APF2 → APF3 → final. Las guías históricas se mantienen como referencia; el README describe la versión vigente.
