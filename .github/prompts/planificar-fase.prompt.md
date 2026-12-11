---
mode: plan
description: Planifica una sola fase del roadmap de Incheky con evidencia. No edita archivos.
---

# Planificar una fase de Incheky

Usa el identificador indicado por el usuario (por ejemplo, Fase 02). El roadmap completo está en docs/roadmap/PLAN-MAESTRO-INCH​​EKY.md.

## Instrucciones
1. Lee el roadmap, CROSS_CLIENT_COORDINATION.md, .github/copilot-instructions.md y Skills aplicables.
2. Inspecciona el código real y pruebas de la fase. Si cambia una API, revisa los consumidores relevantes:
   - Backend: https://github.com/ZadkielIPN/Incheky (master).
   - Angular: https://github.com/ZadkielIPN/InchekyAngular (master).
   - Android: https://github.com/ZadkielIPN/InchekyAndroid (main).
3. Distingue hechos comprobados de hipótesis. Clasifica cada requisito: implementado, parcial, faltante, defectuoso o no aplica. No rehagas lo que ya funciona.
4. Respeta decisiones: monolito Spring Boot; JWT como objetivo pendiente hasta implementarlo; una sucursal operativa preparada para varias; Stripe Checkout alojado; recogida en sucursal; cuenta obligatoria; Flexible Server como DB operativa; imágenes en VM; Angular Signals; Android Java.
5. No propongas microservicios, entrega a domicilio, checkout de invitado, Blob Storage ni reescrituras sin nueva aprobación.

## Entrega del plan
- Objetivo y brecha de la fase.
- Estado actual comprobado con archivos/clases/endpoints/tablas concretos.
- Alcance incluido y excluido.
- Dependencias con fases previas/siguientes.
- Repositorios afectados y secuencia backend → OpenAPI → clientes.
- Archivos probables, justificados por inspección.
- Diseño técnico y alternativas relevantes.
- Migraciones y rollback, si aplican.
- Pruebas y comandos exactos por repositorio.
- Criterios de aceptación verificables y puerta de salida.
- Riesgos de seguridad, compatibilidad, despliegue y datos.
- Orden de tareas pequeñas.

No edites código, configuración, dependencias, SQL ni workflows. No crees commits, ramas, PRs ni despliegues. Si no se indicó fase, pregunta únicamente qué fase del roadmap se debe planificar.


## Contexto de este repositorio
Este repositorio contiene el cliente Android implementado en Java. Consume la API del backend; conserva arquitectura actual, Retrofit/OkHttp y flujos NFC.
