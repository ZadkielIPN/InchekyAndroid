# Plan maestro de Incheky

> Documento rector para planificar y ejecutar Incheky por fases. Todas las fases quedan **pendientes de auditoría** hasta que la Fase 00 contraste el código, la base de datos, OpenAPI y los clientes. Este documento es un plan, no evidencia de que una función esté ausente o implementada.

## 1. Decisiones aprobadas

| Tema | Decisión |
|---|---|
| Backend | Monolito modular Spring Boot. No introducir microservicios. |
| Web | Angular moderno; priorizar Signals y APIs actuales. |
| Android | Código de aplicación Java. Mantener Java y arquitectura existente; no migrar incidentalmente a Kotlin. |
| Autenticación | Spring Security + JWT Bearer es el objetivo aprobado. La sesión actual HttpSession/JSESSIONID puede seguir activa hasta completar una transición coordinada y probada. |
| Sucursales | Una sucursal operativa inicialmente; preparar el modelo para varias sin activar operación multi-sucursal todavía. |
| Pago en línea | Stripe Checkout alojado por Stripe. Incheky no captura ni almacena datos de tarjetas. |
| Entrega | Recogida en sucursal inicialmente. No implementar entrega a domicilio sin nueva aprobación. |
| Compradores | Cuenta obligatoria. No permitir compra como invitado. |
| Base de datos | Azure Database for MySQL Flexible Server sigue siendo la base operativa principal. |
| Imágenes | Mantenerlas en almacenamiento persistente de la VM Azure por ahora. No migrar a Azure Blob Storage sin autorización. |
| Contrato API | El backend es la fuente de verdad para endpoints, DTOs, validaciones, permisos, estados y OpenAPI. |

JWT sigue siendo un objetivo, no una característica ya desplegada. Una sucursal preparada para varias no significa habilitar varias sucursales. Stripe Checkout no significa confiar en el retorno del navegador para confirmar pagos.

## 2. Reglas de ejecución

1. Ejecutar una fase acotada a la vez; no completar varias fases con un solo prompt.
2. Antes de cada fase, comparar el plan con la implementación real y clasificar los requisitos: implementado, parcial, faltante, defectuoso o no aplica.
3. No rehacer funcionalidades existentes que ya funcionan; resolver solo brechas verificadas.
4. Trabajar en ramas feature/fase-NN-descripcion y abrir PR hacia master (backend/web) o main (Android). No trabajar directamente en ramas principales.
5. Si cambia la API, backend primero; generar y validar OpenAPI; después adaptar Angular y/o Android en cambios separados.
6. Mantener compatibilidad hacia atrás cuando corresponda. No retirar sesiones, endpoints, campos ni soporte de clientes antiguos antes de una transición y un criterio de salida documentados.
7. No guardar secretos, tokens, contraseñas, datos de tarjeta ni información personal innecesaria en el repositorio o logs.
8. No ejecutar scripts destructivos ni migraciones sobre producción durante desarrollo/pruebas. Preparar migraciones reversibles y respaldos verificados.
9. No crear commits, pushes, PRs, merges ni despliegues desde los prompts. El usuario controla esas acciones.
10. Cada fase termina con pruebas, auditoría, criterios de aceptación, riesgos conocidos y decisión explícita de continuar.
11. Si falta acceso a otro repositorio, declarar qué no se pudo inspeccionar; nunca afirmar que un cliente remoto fue revisado o modificado si no ocurrió.
12. Agrupar cambios: un commit por repositorio y lote coherente, no un commit por archivo.

## 3. Roadmap por fases

### Fase 00 — Diagnóstico del sistema y cierre de requisitos

**Objetivo:** obtener una línea base verificable de lo que Incheky ya hace y convertir requisitos aprobados en brechas concretas.

**Alcance**
- Revisar backend Spring Boot, Angular y Android; ramas, estructura, dependencias, configuración, pruebas, workflows y documentación.
- Trazar los flujos actuales: autenticación estándar/NFC, estado activo de usuarios, clientes, productos, imágenes, precios, promociones, proveedores, abastecimientos, inventario, ventas, tickets/reportes y administración.
- Inspeccionar esquema MySQL, relaciones, índices y restricciones sin exponer registros personales.
- Revisar Azure: Flexible Server, VM, backend, Apache/proxy, frontend, almacenamiento persistente, variables, secretos y respaldos. Nunca imprimir valores secretos.
- Revisar OpenAPI generado por Springdoc y consumidores Angular/Retrofit.
- Clasificar cada requisito como implementado, parcial, faltante, defectuoso o no aplica; registrar evidencia y dependencias.

**Entregables y puerta de salida**
- Inventario con archivos, clases, endpoints, tablas y pruebas que lo sustenten.
- Matriz de brechas y backlog priorizado.
- Riesgos, dependencias y definición de terminado.
- No iniciar trabajo funcional hasta aprobar la línea base.

### Fase 01 — Fundamentos, configuración y modelo de datos

**Objetivo:** asegurar una base mantenible antes de extender el comercio electrónico.

**Alcance**
- Separar configuración local, CI y producción mediante variables/perfiles; revisar CORS, HTTPS, cookies, uploads, correo y logs.
- Revisar estrategia de evolución de esquema. Diseñar migraciones versionadas/reversibles y evaluar la transición desde ddl-auto=update sin modificar producción a ciegas.
- Documentar límites de módulos del monolito y responsabilidades.
- Revisar índices, restricciones, integridad referencial, transacciones y reglas de borrado lógico/físico.
- Preparar modelo para varias sucursales (relaciones de inventario, ventas, pedidos y usuarios) manteniendo una sola sucursal operativa.
- Definir almacenamiento persistente y rutas públicas controladas para imágenes en la VM.
- Preparar entornos efímeros de prueba; nunca usar la base productiva en CI.

**Puerta de salida**
- Migraciones probadas en base desechable y copia controlada.
- Ningún secreto versionado.
- Integridad y compatibilidad demostradas.
- Diseño multi-sucursal documentado sin activar más sucursales.

### Fase 02 — Identidad, autenticación y autorización

**Objetivo:** migrar al objetivo Spring Security + JWT sin interrumpir clientes actuales.

**Alcance**
- Leer docs/architecture/ADR-001-jwt-authentication.md y verificar versiones reales de Java, Spring Boot y Spring Security.
- Elegir emisor de tokens dentro del monolito o justificar Spring Authorization Server. No confundir Resource Server (validación) con emisión.
- Implementar access JWT de vida corta y refresh opaco con hash/verificador persistido, rotación, detección de reutilización, revocación, logout y control de concurrencia.
- Definir claves, algoritmo permitido, issuer, audience, subject, expiración, jti cuando aplique, almacenamiento y rotación de claves.
- Integrar SecurityFilterChain, principal autenticado, reglas deny-by-default, 401/403 y permisos backend.
- Preservar login estándar/NFC, registro, usuario actual, logout, usuarios activos, roles/permisos y ámbito de sucursal.
- Mantener transición compatible con HttpSession/JSESSIONID hasta que Angular y Android migren y se cumplan criterios de retiro.
- Angular: access token solo en memoria; nunca localStorage/sessionStorage para credenciales. Resolver refresh considerando dominios Azure, cookie HttpOnly/Secure, SameSite, CORS, CSRF y posible BFF/dominio same-site.
- Android: Bearer por OkHttp solo al host API; almacenamiento protegido por Android Keystore para refresh; renovación single-flight y compatibilidad con versiones instaladas.

**Puerta de salida**
- Pruebas para login normal/NFC, usuarios inactivos, roles, permisos, sucursales, expiración, refresh, reutilización, revocación, 401 y 403.
- OpenAPI describe solo funcionalidad implementada.
- Rollout/rollback de clientes definido. No retirar sesiones antiguas hasta demostrar adopción suficiente.

### Fase 03 — Catálogo, inventario y abastecimiento

**Objetivo:** consolidar los datos operativos que sostienen catálogo y ventas.

**Alcance**
- Auditar productos, imágenes, precios, costos promedio, promociones, proveedores, abastecimientos, detalles y movimientos existentes.
- Unificar disponibilidad y actualización de existencias; evitar stock negativo y actualizaciones perdidas.
- Mantener precios, costos, promociones y stock autoritativos en backend.
- Revisar carga/sustitución/visualización/eliminación de imágenes: tipo, tamaño, nombre, permisos y almacenamiento persistente en VM.
- Definir trazabilidad de movimientos y auditoría de ajustes.
- Mantener aislamiento por sucursal preparado, sin activar múltiples sucursales operativas todavía.

**Puerta de salida**
- Pruebas de transacciones/concurrencia para inventario.
- Casos de costo promedio, promociones, disponibilidad, imágenes y restricciones de eliminación.
- Datos existentes conservados y reportes coherentes.

### Fase 04 — Cuentas de compradores y perfil

**Objetivo:** asegurar que cada comprador tenga una cuenta antes de crear un pedido.

**Alcance**
- Verificar registro/modelo de clientes actual antes de extenderlos.
- Definir alta, validación, login/logout, consulta/edición de perfil y recuperación de cuenta según reglas aprobadas.
- Vincular pedidos e historial al cliente autenticado; no aceptar identificadores de cliente arbitrarios del navegador.
- Aplicar estado activo, protección contra enumeración, límites de intentos y validación del lado servidor.
- Minimizar y proteger datos personales.

**Puerta de salida**
- No existe checkout de invitado.
- Cada comprador accede solo a su cuenta e historial.
- Pruebas de registro, duplicados, autenticación, permisos y recuperación.

### Fase 05 — Carrito y ciclo de vida de pedidos

**Objetivo:** transformar selección de productos en pedidos persistentes y consistentes.

**Alcance**
- Definir carrito, cantidades, vigencia y disponibilidad.
- Al confirmar, recalcular precios, promociones, impuestos/cargos aplicables (solo si se definen) y totales en backend.
- Crear pedido y partidas en transacción; definir estados y transiciones válidas.
- Diseñar reserva/liberación de stock para evitar sobreventa durante pago.
- Asociar pedido con cuenta y sucursal de recogida.
- Definir cancelación, expiración de checkout y recuperación ante errores sin marcar pagos como exitosos.

**Puerta de salida**
- Totales calculados exclusivamente por backend.
- Idempotencia y concurrencia probadas.
- Transiciones inválidas bloqueadas y auditadas.

### Fase 06 — Pagos en línea con Stripe Checkout

**Objetivo:** cobrar pedidos mediante Checkout alojado por Stripe.

**Alcance**
- Crear Checkout Sessions en backend usando pedido persistido e importes recalculados.
- No aceptar del cliente importes, moneda, descuentos, estado de pago ni propiedad del pedido como fuente confiable.
- Verificar firma de webhooks y procesarlos idempotentemente; manejar eventos repetidos, tardíos y fuera de orden.
- Separar estados de pedido, intento de pago y estado confirmado por Stripe.
- Definir expiración, cancelación, pagos fallidos, reintentos y reembolsos conforme a reglas aprobadas.
- Guardar solo identificadores/metadatos necesarios. Nunca almacenar tarjeta, CVC ni datos sensibles de pago.
- Usar Stripe Test Mode y secretos de prueba en entornos no productivos.

**Puerta de salida**
- El retorno del navegador nunca confirma por sí mismo un pago.
- Webhooks verificados y repetibles sin doble cobro ni doble transición.
- Pruebas de pago exitoso, fallido, cancelado, repetido y tardío.
- Producción no se habilita sin revisar el flujo y secretos.

### Fase 07 — Recogida en sucursal y operación de pedidos

**Objetivo:** cerrar el ciclo desde pedido pagado hasta entrega presencial.

**Alcance**
- Implementar únicamente recogida en sucursal.
- Definir estados operativos (por ejemplo, pendiente, pagado, preparando, listo para recoger, entregado, cancelado) y validar la máquina de estados final.
- Asignar la sucursal de recogida según la única sucursal operativa inicial.
- Dar al personal autorizado vistas/acciones para preparar, marcar listo y confirmar entrega.
- Validar identidad/estado del pedido; impedir entregas duplicadas.
- Registrar quién realiza cada transición.

**Puerta de salida**
- No existe selección ni promesa de entrega a domicilio.
- Solo personal autorizado altera estados operativos.
- Inventario, pedido, pago y entrega permanecen consistentes.

### Fase 08 — Experiencia de compra web en Angular

**Objetivo:** integrar capacidades de comprador en la web existente sin duplicar reglas de negocio.

**Alcance**
- Inspeccionar rutas, componentes, servicios, Signals, guards, interceptors y estilos actuales.
- Implementar/completar catálogo público, detalle, disponibilidad, registro/login, perfil, carrito, confirmación e historial.
- Redirigir al Checkout alojado usando la URL/session creada por backend.
- Mostrar estados de pago/pedido confirmados por backend; no inferir éxito desde parámetros de URL.
- Gestionar recogida, errores, carga, vacío y accesibilidad.
- Mantener Angular moderno con Signals/APIs actuales.
- Aplicar la estrategia de autenticación de navegador definida en Fase 02.

**Puerta de salida**
- Flujos web completos contra API real y OpenAPI vigente.
- Pruebas unitarias/integración de rutas, guards, servicios, carrito, pagos y estados.
- Ningún cálculo financiero o permiso autoritativo en frontend.

### Fase 09 — Experiencia operativa web y administración

**Objetivo:** mejorar operación diaria de administradores y personal sin saltarse permisos.

**Alcance**
- Auditar pantallas administrativas existentes y conservar funcionalidades válidas.
- Completar vistas para productos, inventario, abastecimientos, proveedores, promociones, pedidos y preparación/entrega según roles.
- Backend valida cada acción y ámbito de sucursal.
- Revisar filtros, búsqueda, paginación, exportaciones, tickets y reportes.
- Mantener Signals y convenciones modernas de Angular.

**Puerta de salida**
- Matriz rol/acción probada en backend y reflejada en UI.
- Reportes reconciliados con datos transaccionales.
- No se expone información de otras sucursales.

### Fase 10 — Integración del cliente Android

**Objetivo:** mantener Android sincronizado con contrato real y operaciones que le corresponden.

**Alcance**
- Auditar funcionalidades Android y determinar cuáles son operativas/internas o de comprador; no asumir paridad completa con web.
- Actualizar Retrofit, DTOs, repositorios, ViewModels, interceptores y navegación con OpenAPI real.
- Integrar JWT solo después de que backend publique el contrato y rollout sea compatible.
- Preservar NFC, roles, usuario activo y permisos.
- Mantener Java, arquitectura y componentes existentes; no migrar a Kotlin/Compose incidentalmente.
- Gestionar estados offline, errores, renovación y versiones instaladas.

**Puerta de salida**
- Compilación y pruebas Android ejecutadas en entorno disponible.
- Flujos NFC/auth/API y compatibilidad probados.
- No cambiar firma, permisos de producción ni distribución sin aprobación.

### Fase 11 — Correos, comprobantes y notificaciones

**Objetivo:** comunicar eventos relevantes de forma confiable.

**Alcance**
- Auditar correo/plantillas actuales.
- Definir notificaciones de seguridad/registro si se aprueban, pedido recibido, pago confirmado, cancelación y pedido listo.
- Generar comprobantes/tickets desde datos confirmados por backend.
- Implementar idempotencia, reintentos controlados y registro de fallos sin exponer datos privados.
- Una falla de correo no revierte un pago confirmado.

**Puerta de salida**
- Notificaciones vinculadas a eventos persistidos y estados confirmados.
- Reintentos no duplican operaciones críticas.
- Plantillas y datos validados.

### Fase 12 — Calidad, seguridad y aceptación integral

**Objetivo:** probar el sistema completo y corregir riesgos antes de producción.

**Alcance**
- Pruebas unitarias, integración, contrato OpenAPI y end-to-end entre backend/clientes.
- Pruebas de permisos, sucursal, datos de compradores, autenticación, uploads, pagos y webhooks.
- Revisar OWASP: validación, CSRF/CORS, control de acceso, secretos y logs.
- Revisar accesibilidad, navegación móvil, rendimiento, errores y observabilidad.
- Probar restauración de DB e imágenes desde respaldos.
- Usar exclusivamente entornos y datos controlados.

**Puerta de salida**
- Ningún defecto crítico/alto abierto sin aceptación explícita del riesgo.
- Evidencia reproducible de pruebas.
- Aprobación funcional de compra y operación existente.

### Fase 13 — Preparación de producción, despliegue y operación

**Objetivo:** desplegar de forma repetible y recuperable.

**Alcance**
- CI en pushes de ramas de trabajo y Pull Requests: compilar, probar y validar contrato; no despliega.
- Despliegue automático solo después de integrar en master backend/Angular. Android usa su proceso de publicación aprobado.
- Desplegar backend/frontend de forma coordinada con versiones API compatibles.
- Mantener Flexible Server como DB operativa e imágenes en VM por ahora.
- Respaldar DB e imágenes por separado, conservar copias fuera del único disco/VM y probar restauraciones.
- Verificar HTTPS, dominios, CORS, webhooks Stripe, variables, secretos, correo, monitoreo, alertas y mínimo privilegio.
- Definir release gradual, monitoreo, rollback de aplicación y recuperación de datos.

**Puerta de salida**
- Checklist de producción aprobado.
- Backup de DB e imágenes probado mediante restauración.
- Despliegue, rollback y responsables documentados.
- Stripe Live Mode y retiro de sesión antigua solo con aprobación expresa.

## 4. Fuera del alcance aprobado por ahora

No implementar ni asumir como requisitos sin nueva decisión:
- entrega a domicilio o cálculo de envío;
- compra como invitado;
- operación activa de varias sucursales;
- migración de imágenes a Azure Blob Storage;
- microservicios;
- captura directa o almacenamiento de datos de tarjeta;
- migración general Android Java → Kotlin o Views → Compose.

## 5. Criterio común de cierre

Una fase solo se completa cuando el alcance corresponde a brechas verificadas; se respetan decisiones aprobadas; backend/clientes afectados están coordinados; build, pruebas y OpenAPI aplicables pasan y quedan registrados; riesgos/migraciones/rollback están documentados; la auditoría no encuentra bloqueadores; y el PR está listo para revisión. Integrar el PR y desplegar son decisiones separadas.