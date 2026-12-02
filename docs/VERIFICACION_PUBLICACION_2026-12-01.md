# Verificación previa a publicación — 01/12/2026

Se verificó la versión final con gestión de empleados, mensajes de usuario y auditoría de seguridad.

| Comprobación | Resultado |
|---|---|
| `mvnw.cmd test`, Java 21 | 47 pruebas; 0 fallos, 0 errores, 0 omitidas |
| `npm test` | 19 pruebas aprobadas |
| `npm run publish` | Angular compilado y copiado a los recursos estáticos de Spring Boot |
| Configuración privada y registros | Excluidos mediante `.gitignore` |

Las pruebas Java utilizaron H2 en memoria. Esta ejecución no inició un servidor de demostración ni modificó la base comercial PostgreSQL. La evidencia anterior de integración con PostgreSQL se documenta por separado en [la verificación del 30/11](VERIFICACION_FINAL_2026-11-30.md); no se presenta como una nueva ejecución.

La compilación local usó Node 25 y terminó correctamente con una advertencia sobre versiones impares. Para reproducir el entorno se recomienda Node 24, conforme al README.

El README del equipo publicado el 22/11 se conserva en [el documento histórico APF3](README_APF3_REVISION_EQUIPO.md). El README principal describe la entrega final.
