---
mode: ask
description: Audita una fase de Incheky contra el plan aprobado. Solo lectura.
---

# Auditar una fase de Incheky

Realiza revisión crítica, de solo lectura, de la fase y sus cambios. Lee roadmap, plan aprobado, CROSS_CLIENT_COORDINATION.md, instrucciones y Skills aplicables.

## Revisiones
1. Compara diff y comportamiento con el alcance aprobado; detecta cambios omitidos, extras y duplicaciones.
2. Comprueba arquitectura, responsabilidades, contratos, validaciones, autorización, transacciones y errores.
3. Revisa migraciones SQL, integridad, reversibilidad, datos existentes y riesgo de despliegue.
4. Revisa seguridad: autenticación real vs objetivo, usuarios inactivos, roles, permisos, sucursal, CORS/CSRF, secretos, logs, uploads y datos expuestos.
5. Stripe: Checkout alojado, importes backend, firma de webhooks, idempotencia y que el redirect no marque pagos como exitosos.
6. Pedidos: cuenta obligatoria, sin checkout invitado, estados válidos, reserva de stock y recogida.
7. Comprueba compatibilidad Angular/Android cuando cambie contrato; backend/OpenAPI es fuente de verdad.
8. Revisa workflows: CI valida ramas/PR; Azure despliega solo después de integrar a la rama principal. Nunca desplegar desde feature o PR.
9. Ejecuta comandos solo si son seguros y no acceden a producción. Si no puedes ejecutarlos, dilo.

## Informe
- Bloqueadores: defectos que impiden integrar.
- Altos: riesgos que deben resolverse antes de producción.
- Medios/bajos: mejoras y deuda técnica.
- Cobertura: criterios satisfechos y pendientes.
- Pruebas: comandos ejecutados y resultados reales.
- Compatibilidad: contratos y clientes afectados.
- Decisión: aprobado, aprobado con pendientes no bloqueantes o requiere cambios.

No edites archivos, no corrijas código, no crees commits ni despliegues. Indica archivo y ubicación aproximada para cada hallazgo.


## Contexto de este repositorio
Este repositorio contiene el cliente Android implementado en Java. Consume la API del backend; conserva arquitectura actual, Retrofit/OkHttp y flujos NFC.
