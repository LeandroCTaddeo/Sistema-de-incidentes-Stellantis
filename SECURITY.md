# Seguridad de Sistema de incidentes Stellantis

El cliente JavaFX solo recibe el token y la URL. En local vinculá API_INTERNAL_USER a una cuenta activa con el mismo rol. Usá el perfil corporate para acceso remoto, con TLS y OIDC. Reservá las credenciales PostgreSQL y el directorio de imágenes al backend. Revisá las reglas de firma, asignación y PDF tras cambios de rol.

## Mantenimiento

- Separá cuentas, datos y secretos por entorno. No incluyas credenciales, expedientes ni reportes privados en el repositorio o en artefactos. Los ejemplos de variables son inventarios, no cargadores automáticos.
- Antes de cada versión revisá cambios de permisos, restauración y pruebas de regresión. En Java ejecutá Maven test en cada módulo. Revisá mensualmente dependencias, versiones de ejecución, alertas y revisiones fijadas de Actions. Atendé de inmediato alertas críticas.
- Limitá el acceso y la retención de bitácoras, exportaciones y copias. Ante una exposición, restringí acceso, preservá evidencia privada, reemplazá el secreto en su proveedor e invalidá sesiones afectadas. Verificá que el anterior ya no funcione.

## Reporte confidencial

Usá el canal privado del responsable de la instalación o la opción privada de seguridad del repositorio si está habilitada. Indicá versión, componente, impacto y pasos con datos ficticios. Omití tokens, documentos de identidad, imágenes de personas y registros completos. No abras incidencias públicas con información sensible.
