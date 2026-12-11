# Incheky Android — Copilot Instructions

Estas instrucciones aplican a todo el repositorio Android. Responde en español salvo que el usuario solicite otro idioma; conserva en inglés los identificadores, APIs y términos técnicos.

## Identidad y estado real del proyecto

- Repositorio Android: `ZadkielIPN/InchekyAndroid`.
- Backend: `ZadkielIPN/Incheky`.
- Frontend web: `ZadkielIPN/InchekyAngular`.
- La aplicación está implementada actualmente en **Java**, con Gradle Kotlin DSL (`*.gradle.kts`). No confundas Kotlin DSL de Gradle con código de aplicación Kotlin.
- La estructura documentada usa una Activity anfitriona, Fragments, Navigation, View Binding, ViewModels y LiveData. Verifica el código actual antes de asumir que esa descripción sigue vigente.
- La configuración inspeccionada usa Android Gradle Plugin 9.0.1, Java source/target 17, minSdk 26 y compile/target SDK 36. Comprueba siempre los archivos Gradle y el catálogo de versiones antes de cambiar versiones.
- Retrofit + Gson, OkHttp, AndroidX Lifecycle, Navigation y Glide ya forman parte del proyecto. Reutiliza dependencias existentes.

## Flujo obligatorio de trabajo

1. Inspecciona el módulo, clases, layouts, navegación, recursos y pruebas relacionados antes de editar.
2. Traza el flujo completo: Fragment/Activity → ViewModel → Repository → Retrofit API → backend.
3. Revisa `GUIA_DESARROLLO.md` y las Skills relevantes de `.github/skills/`.
4. Para cambios de API, contrasta el controlador/DTO real del backend y el consumidor Angular cuando estén disponibles.
5. Propón el alcance y los archivos afectados antes de una reestructuración amplia.
6. Haz el cambio mínimo coherente, manteniendo compatibilidad funcional.
7. Ejecuta las tareas Gradle pertinentes si el entorno lo permite y reporta los comandos y resultados reales. Nunca afirmes que compiló o pasó pruebas si no se ejecutó.

## Arquitectura y código Android

- Conserva la separación entre UI, ViewModels, repositorios, API remota y modelos.
- Los Fragments muestran estado y manejan interacción; la lógica de presentación vive en ViewModels; las llamadas HTTP y el acceso a datos viven en repositorios.
- Evita llamadas Retrofit directamente desde Activities o Fragments.
- Respeta el ciclo de vida Android; no retengas Views, Activities o Contexts de pantalla en objetos de larga vida.
- Usa View Binding y Navigation siguiendo los patrones existentes.
- Maneja estados de carga, éxito, vacío y error. No dejes la UI bloqueada tras errores o cancelaciones.
- Mantén las operaciones de red fuera del hilo principal.
- No introduzcas Compose, Hilt, Room, coroutines u otras tecnologías como parte de una tarea no relacionada sin justificar el beneficio y el impacto.
- No reorganices paquetes ni cambies toda la arquitectura como limpieza incidental.

## Política Java y Kotlin

- El código de aplicación actual es Java. Mantén Java en archivos existentes salvo que la tarea solicite explícitamente migrarlos.
- La adopción de Kotlin es gradual y opcional; no es requisito para integrar las Skills ni para coordinar los clientes.
- No conviertas el proyecto completo a Kotlin, no migres Java automáticamente y no habilites el plugin Kotlin ni cambies AGP/Gradle solo por preferencia.
- Si se aprueba Kotlin, primero verifica compatibilidad entre AGP, Gradle, JDK y Kotlin; habilita Kotlin en una rama separada y prueba una clase pequeña aislada.
- Para nuevas clases Kotlin, conserva interoperabilidad Java/Kotlin y las APIs públicas existentes. Migra una unidad pequeña (por ejemplo, una utilidad o clase nueva sin efectos en sesión/API) cada vez.
- No combines una migración de lenguaje con cambios de autenticación, Retrofit, navegación o estructura de paquetes.
- No conviertas modelos Lombok/Gson ni callbacks a data classes/coroutines sin revisar constructores, nombres JSON, nullability, serialización y compatibilidad.

## Contrato API compartido

El backend es la fuente de verdad para rutas, métodos, DTOs, validaciones, códigos HTTP, permisos y autenticación.

- Verifica los controladores, DTOs y configuración reales del backend; no inventes campos, rutas, enums o respuestas basándote solo en la guía.
- Base URL, rutas, query params, paginación, nombres multipart y tipos de contenido forman parte del contrato.
- La paginación actual documentada usa índices base cero y respuestas con `content`, `number` y `totalPages`; compruébalo en el endpoint concreto.
- Para multipart, conserva exactamente los nombres de partes del backend. No establezcas manualmente el boundary.
- No cambies un request para que encaje en Android si eso contradice backend o Angular.
- La especificación OpenAPI servida por Springdoc en el backend es la referencia generada; consulta el endpoint `/v3/api-docs` del entorno correspondiente cuando esté disponible. La guía y los modelos cliente son referencias auxiliares, no una fuente superior al código/contrato desplegado.

## Autenticación y seguridad

- La arquitectura objetivo aprobada es Spring Security con JWT bearer access tokens para las operaciones protegidas.
- La implementación actual documentada puede seguir usando HttpSession/JSESSIONID y SessionCookieJar. No afirmes que JWT está implementado ni retires el mecanismo actual hasta que backend publique el nuevo contrato y exista un plan de rollout para las versiones Android instaladas.
- Después del cutover, envía access tokens mediante Authorization: Bearer solo al host de API configurado.
- Mantén access tokens en memoria cuando sea práctico y protege refresh credentials mediante almacenamiento respaldado por Android Keystore; no guardes bearer/refresh tokens en SharedPreferences ordinarias en texto plano.
- Implementa renovación single-flight, reintento máximo una vez tras renovar y manejo distinto de 401 (no autenticado) y 403 (prohibido).
- Conserva login estándar, NFC, registro, usuario actual y logout según el contrato real.
- No confíes en roles guardados localmente; backend aplica roles, permisos y ámbito de sucursal.
- Nunca registres contraseñas, cookies, identificadores de sesión, tokens, Authorization headers o claves privadas.
- Usa HTTPS en producción y no relajes la configuración TLS para resolver errores.
- Para cambios de seguridad carga `.github/skills/incheky-android-session-security/SKILL.md` y `.github/skills/incheky-api-contract/SKILL.md`; coordina con backend y Angular.

## Configuración y secretos

- No hardcodees secretos ni credenciales.
- Verifica `BuildConfig.API_BASE_URL`, placeholders y build types antes de cambiar endpoints.
- No reemplaces URLs de producción ni cambies firma, permisos o configuración de despliegue sin autorización explícita.
- No guardes contraseñas ni datos sensibles en preferencias. El almacenamiento privado no equivale a cifrado.

## Verificación y alcance

- Consulta las tareas disponibles con Gradle Wrapper antes de ejecutarlas.
- Prioriza pruebas unitarias y de ViewModel/Repository relevantes, después `assembleDebug`.
- No uses servicios o bases de datos de producción en pruebas.
- No modifiques datos productivos, secretos, firma ni despliegues como efecto secundario.
- No crees commits, pushes ni PRs salvo que el usuario lo solicite explícitamente.

## Skills especializadas

- `android-development`: arquitectura, Java/Kotlin, UI, ViewModels y repositorios.
- `incheky-api-contract`: contratos compartidos con Spring Boot y Angular.
- `incheky-android-session-security`: cookies, sesión y futura integración Spring Security.
- `android-testing`: estrategia y ejecución de pruebas Android.


## Coordinación con los otros clientes
- Backend: https://github.com/ZadkielIPN/Incheky (master).
- Angular: https://github.com/ZadkielIPN/InchekyAngular (master).
- Android: https://github.com/ZadkielIPN/InchekyAndroid (main).
- En cambios de contrato, sesión, roles o reglas de negocio, consulta los repositorios afectados y sigue `CROSS_CLIENT_COORDINATION.md`.
- Las Skills no se comunican ni sincronizan automáticamente; declara cualquier repositorio que no hayas podido inspeccionar.
