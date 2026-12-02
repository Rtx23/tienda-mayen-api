# Contrato de endpoints de la entrega final

Las rutas privadas requieren `Authorization: Bearer <token>`. Los cuerpos son JSON. Errores comunes: 400 validación, 401 autenticación, 403 permisos, 404 recurso inexistente, 409 conflicto de negocio.

| Método | Ruta | Acceso | Entrada / respuesta |
|---|---|---|---|
| GET | `/api/public/ping` | Público | Comprobación del servidor |
| POST | `/api/auth/login` | Público | `{username,password}` → JWT, roles y expiración |
| GET | `/api/productos` | LECTOR, EDITOR, ADMIN | Lista de productos |
| GET | `/api/productos/{id}` | LECTOR, EDITOR, ADMIN | Producto o 404 |
| GET | `/api/productos/stock-bajo` | LECTOR, EDITOR, ADMIN | Productos con stock menor o igual al mínimo |
| GET | `/api/productos/sin-stock` | LECTOR, EDITOR, ADMIN | Productos agotados |
| POST | `/api/productos` | EDITOR, ADMIN | Producto sin ID → 201 |
| PUT | `/api/productos/{id}` | EDITOR, ADMIN | Datos actualizados → 200 |
| DELETE | `/api/productos/{id}` | ADMIN | 204; 409 si está asociado a ventas |
| POST | `/api/ventas` | EDITOR, ADMIN | `{items:[{productoId,cantidad}]}` → 201; descuenta stock |
| GET | `/api/ventas` | EDITOR, ADMIN | Historial |
| GET | `/api/ventas/{id}` | EDITOR, ADMIN | Venta con detalle o 404 |
| GET | `/api/admin/empleados` | ADMIN | Lista de editores/lectores sin contraseñas |
| POST | `/api/admin/empleados` | ADMIN | `{username,password,rol}` → 201; rol EDITOR o LECTOR |
| DELETE | `/api/admin/datos-comerciales` | ADMIN + confirmación explícita | Limpieza de datos comerciales; revisar guía específica antes de ejecutar |

Producto de entrada: `nombre`, `precio`, `stock`, `stockMinimo`, `fechaVencimiento` en formato `YYYY-MM-DD`. Los IDs los genera el servidor. La colección final incluye datos de práctica y no debe ejecutarse sobre registros que se deban conservar intactos.

Las cuentas de empleado se guardan en `usuarios` con BCrypt. `Empleado` es el modelo público; `UsuarioEntity` permanece en el adaptador de persistencia. La autorización de alta se aplica en la cadena de seguridad y en el controlador.
