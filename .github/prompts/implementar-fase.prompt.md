---
mode: agent
description: Implementa solo una fase de Incheky después de aprobar su plan.
---

# Implementar una fase aprobada de Incheky

Implementa exclusivamente la fase y el plan aprobados en esta conversación. Usa docs/roadmap/PLAN-MAESTRO-INCH​​EKY.md y CROSS_CLIENT_COORDINATION.md.

## Antes de editar
1. Confirma fase, plan aprobado, repositorios involucrados y criterios de aceptación.
2. Revisa rama y estado Git. Nunca trabajes directamente en master/main. Si estás en la rama principal, detente y pide seleccionar/crear una rama feature; no cambies de rama por tu cuenta.
3. Inspecciona archivos reales y Skills. Si el código difiere del plan, informa antes de ampliar alcance.
4. Cambia solo archivos de esta fase. No hagas refactors ajenos ni upgrades sin necesidad demostrada.

## Reglas
- Backend es fuente de verdad. Si cambia API, modifica y prueba backend primero; genera/valida OpenAPI; después adapta Angular/Android con el contrato real.
- Mantén monolito Spring Boot; no microservicios.
- Conserva autenticación actual hasta que la migración JWT coordinada se implemente y apruebe. No confundas objetivo con despliegue.
- Preserva login estándar/NFC, usuarios activos, roles, permisos y restricciones de sucursal.
- Mantén una sucursal operativa; no actives varias.
- Stripe solo con Checkout alojado. Backend calcula importes; estado de pago se confirma con webhooks verificados/idempotentes, nunca con redirect del navegador.
- No almacenes datos de tarjetas ni uses secretos reales en pruebas.
- No permitas checkout de invitado. La recogida en sucursal es la modalidad inicial.
- Flexible Server sigue como DB operativa e imágenes siguen en VM. No migres a Blob Storage sin aprobación.
- Angular: prioriza Signals y APIs modernas, siguiendo convenciones existentes.
- Android: conserva Java, Retrofit/OkHttp y arquitectura actual. No migres a Kotlin/Compose incidentalmente.
- No uses producción para pruebas ni alteres datos productivos. Migraciones justificadas, revisadas y con rollback.
- Nunca registres contraseñas, sesiones, cookies, JWT, refresh tokens, claves ni datos financieros privados.

## Implementación
- Trabaja en pasos pequeños dentro del alcance aprobado.
- Añade/actualiza pruebas de comportamiento y regresión.
- Actualiza OpenAPI solo para comportamiento implementado.
- Si el cambio afecta otro repositorio sin acceso real a sus archivos, no afirmes que lo actualizaste; documenta el contrato y el pendiente.
- No modifiques secretos GitHub/Azure, configuración de producción, firma Android ni recursos cloud.
- No crees commits, push, PR, merge ni despliegues; deja los cambios listos para revisión.

## Al terminar
Informa archivos modificados, comportamiento, pruebas ejecutadas/resultados, pruebas no ejecutadas, cambios de contrato, migraciones/rollback, riesgos y criterios de aceptación cumplidos/no cumplidos. Si aparece una decisión fuera del plan, detente y solicita únicamente esa decisión.


## Contexto de este repositorio
Este repositorio contiene el cliente Android implementado en Java. Consume la API del backend; conserva arquitectura actual, Retrofit/OkHttp y flujos NFC.
