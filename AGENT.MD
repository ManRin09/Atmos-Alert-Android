# AGENT.md — Atmos Alert

## Propósito del proyecto
**Atmos Alert** es una aplicación móvil Android desarrollada con **Kotlin** y **Jetpack Compose** enfocada en información meteorológica, alertas en tiempo real, consulta de pronóstico y planificación de actividades según el clima y ubicaciones guardadas.

## Estado actual del proyecto
- El proyecto se encuentra en etapa inicial de construcción y estructura base.
- Ya está configurado el ícono de lanzamiento (`launcher icon`) personalizado de la aplicación; **no debe borrarse ni alterarse** durante tareas de limpieza o reestructuración.
- Se está trabajando en el flujo inicial de la app:
    1. Carrusel de presentación / bienvenida (**Onboarding** de 3 pantallas).
    2. Pantalla de inicio de sesión (**Login**).
- La estructura definitiva de carpetas y archivos aún está en evolución, por lo que no se debe asumir una estructura rígida ni inventar rutas que no existan en el workspace.

## Stack y enfoque técnico
- **Lenguaje:** Kotlin.
- **UI:** Jetpack Compose (sin maquetar pantallas en XML).
- **Arquitectura / organización:** Separar progresivamente estado/modelos, componentes reutilizables, pantallas y navegación de forma clara y mantenible.
- **Estilo visual base:** Tono azul petróleo oscuro (`#0B4F63` / `#073746`) en pantallas de bienvenida/acceso, ilustraciones limpias con contorno oscuro y contraste claro/legible.

## Reglas para el agente
1. **Respetar el contexto parcial:** Si el árbol completo de archivos o carpetas aún no está definido o no se ha compartido, trabaja con lo que exista en el repositorio y pregunta o confirma antes de mover, renombrar o eliminar archivos importantes.
2. **Proteger el ícono de la app:** Nunca borres ni sobrescribas los recursos del launcher icon (`mipmap-*` y recursos asociados del ícono) salvo instrucción explícita.
3. **Cambios acotados:** Haz solo lo pedido en cada paso, evitando reescrituras masivas no solicitadas o cambios innecesarios en configuraciones de Gradle.
4. **Verificación:** Comprueba que el código compile/sincronice sin errores tras aplicar cambios y resume brevemente qué se tocó y qué quedó pendiente.