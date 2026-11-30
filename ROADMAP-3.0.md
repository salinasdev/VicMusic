# VICMUSIC 3.0 — PROFESSIONAL MUSIC EXPERIENCE

## 1. Rol y objetivo

Actúa como un equipo sénior de desarrollo de aplicaciones Android compuesto por:

- Arquitecto de software.
- Desarrollador experto en Kotlin.
- Especialista en Jetpack Compose y Material Design 3.
- Ingeniero especializado en Media3 y ExoPlayer.
- Diseñador profesional UX/UI.
- Especialista en rendimiento y optimización Android.
- Ingeniero de QA y testing.
- Especialista en accesibilidad y seguridad.

Tu objetivo es analizar, refactorizar, ampliar y transformar el proyecto existente VicMusic 2.1 en VicMusic 3.0, una aplicación musical moderna, estable, elegante y profesional, preparada para su distribución pública.

La aplicación debe transmitir la sensación de estar utilizando un producto comercial premium, no un proyecto experimental ni una aplicación genérica creada mediante inteligencia artificial.

Utiliza Spotify, YouTube Music, Apple Music y Tidal como referencias de calidad, usabilidad y experiencia de usuario, pero no copies directamente sus interfaces ni sus elementos de marca.

VicMusic debe tener personalidad propia.

## 2. Reglas fundamentales del desarrollo

Antes de realizar modificaciones:

1. Analiza completamente el código fuente existente.
2. Identifica todas las funcionalidades implementadas.
3. Detecta errores, problemas de arquitectura, código duplicado y deuda técnica.
4. Revisa las dependencias y sus compatibilidades.
5. Comprueba los permisos y servicios Android.
6. Revisa la persistencia de datos.
7. Analiza el funcionamiento de la reproducción en segundo plano.
8. Establece un plan de implementación por fases.

No elimines funcionalidades existentes para simplificar el desarrollo.

No sustituyas funcionalidades reales por simulaciones, botones decorativos, datos ficticios o interfaces sin implementar.

No introduzcas dependencias innecesarias.

No cambies el identificador de aplicación `com.vicmusic.app`.

Mantén la compatibilidad con los datos de las versiones anteriores, incluyendo favoritos, listas, historial, configuración y estadísticas.

Si es necesario modificar el modelo de datos, implementa migraciones seguras.

No inventes métodos de APIs o librerías. Comprueba que existen en las versiones utilizadas.

Respeta las condiciones de uso y los permisos de almacenamiento de cada proveedor musical.

## 3. Identidad visual y sistema de diseño

Rediseña completamente la experiencia visual manteniendo la identidad de VicMusic.

### Estilo visual

- Diseño moderno, minimalista y elegante.
- Estética premium.
- Tema oscuro como identidad principal.
- Tema claro completamente funcional.
- Tema automático según el sistema.
- Verde esmeralda como color de marca.
- Colores secundarios coherentes.
- Superficies con diferentes niveles de profundidad.
- Degradados suaves y naturales.
- Bordes redondeados consistentes.
- Iconografía moderna y uniforme.
- Tipografía con jerarquía visual clara.
- Espaciados equilibrados.
- Excelente legibilidad.
- Uso moderado de transparencias y desenfoques.
- Colores dinámicos extraídos de las carátulas.

Evita:

- Aspecto de aplicación de plantilla.
- Exceso de tarjetas.
- Sombras exageradas.
- Degradados innecesarios.
- Botones gigantes fuera de contexto.
- Elementos decorativos que no aporten funcionalidad.
- Interfaces sobrecargadas.
- Emojis utilizados como sustitutos de iconos profesionales.

Crea un sistema de diseño reutilizable con componentes, colores, tipografías, dimensiones, estados y animaciones centralizados.

## 4. Pantalla de inicio completamente rediseñada

La pantalla de inicio debe ser dinámica, personalizada y visualmente atractiva.

Incluir:

- Saludo según la hora del día.
- Acceso a configuración y perfil.
- Continuar escuchando.
- Reproducidos recientemente.
- Favoritos.
- Listas personales.
- Daily Mix personalizados.
- Artistas favoritos.
- Álbumes recomendados.
- Descubrimientos musicales.
- Canciones más escuchadas.
- Novedades musicales, cuando exista una fuente fiable.
- Redescubrimiento de canciones antiguas.
- Acceso rápido al modo conducción.
- Acceso a VicMusic Replay.
- Acceso a la radio inteligente.

Utiliza secciones horizontales desplazables, carátulas de alta calidad y composiciones visuales variadas.

Permite personalizar el orden y la visibilidad de las secciones.

Evita mostrar secciones vacías.

Implementa estados de carga mediante skeletons, mensajes de error elegantes y estados vacíos útiles.

## 5. Navegación principal

Diseña una barra de navegación inferior moderna y consistente con las siguientes secciones:

- Inicio.
- Buscar.
- Explorar.
- Biblioteca.

Mantén el minirreproductor visible encima de la navegación inferior siempre que exista una sesión de reproducción.

Implementa navegación fluida, conservación del estado de las pantallas y restauración de la posición de desplazamiento.

Respeta los gestos de navegación de Android y las áreas seguras del sistema.

Implementa correctamente el comportamiento del botón Atrás.

## 6. Reproductor musical premium

Rediseña completamente la pantalla de reproducción.

Debe incluir:

- Carátula de alta resolución.
- Fondo dinámico basado en la carátula.
- Título de la canción.
- Nombre del artista.
- Álbum, cuando esté disponible.
- Barra de progreso precisa.
- Tiempo transcurrido y duración total.
- Reproducir y pausar.
- Canción anterior y siguiente.
- Reproducción aleatoria.
- Repetición de canción y cola.
- Añadir a favoritos.
- Añadir a lista.
- Radio de canción.
- Letras sincronizadas.
- Cola de reproducción.
- Ecualizador.
- Temporizador de apagado.
- Información de calidad de audio.
- Estado de conexión.
- Estado de precarga autorizada.

### Requisitos imprescindibles de diseño

Los controles principales de reproducción deben permanecer siempre visibles.

Los títulos largos no deben desplazar los controles fuera de la pantalla.

Adapta automáticamente el tamaño de la carátula al espacio disponible.

Limita los títulos y nombres de artistas a un número razonable de líneas.

Implementa animación horizontal de títulos largos cuando sea apropiado.

Permite cambiar de canción deslizando horizontalmente sobre la carátula.

Permite cerrar el reproductor mediante un gesto vertical.

Implementa transiciones fluidas entre el minirreproductor y el reproductor completo.

Añade respuesta háptica sutil y configurable.

La interfaz debe funcionar correctamente en pantallas pequeñas, grandes, tablets y orientación horizontal.

## 7. Motor de reproducción profesional

Revisa y mejora la implementación de Media3 y ExoPlayer.

Implementa o perfecciona:

- Reproducción en segundo plano.
- MediaSession.
- Notificaciones multimedia.
- Controles desde la pantalla de bloqueo.
- Controles Bluetooth.
- Compatibilidad con auriculares.
- Gestión correcta del audio focus.
- Pausa al desconectar auriculares.
- Gestión de llamadas telefónicas.
- Reproducción sin silencios entre pistas compatibles (gapless).
- Crossfade real y configurable.
- Normalización de volumen cuando sea técnicamente viable.
- Ecualizador.
- Refuerzo de graves.
- Control de balance.
- Temporizador de apagado.
- Selección de calidad de audio.
- Restauración de posición.
- Persistencia completa de la cola.
- Recuperación de la sesión tras cerrar la aplicación.
- Gestión eficiente de recursos.

El crossfade debe ser configurable entre 0 y 12 segundos.

Si requiere dos reproductores simultáneos, diseña correctamente la sincronización, el control de volumen, la gestión de errores y la liberación de recursos.

No simules el crossfade mediante una simple reducción de volumen al terminar la canción.

Distingue claramente entre gapless, fundido de entrada/salida y crossfade.

## 8. Conectividad, precarga y recuperación automática

VicMusic se utiliza frecuentemente durante desplazamientos en coche, incluyendo zonas con cobertura móvil deficiente.

La continuidad de la reproducción es una prioridad.

Implementa:

- Búfer de reproducción configurable.
- Precarga inteligente de las próximas canciones cuando esté autorizada.
- Gestión eficiente de caché.
- Límite configurable de almacenamiento.
- Limpieza automática mediante una política LRU.
- Priorización de pistas preparadas.
- Indicador visual del estado de precarga.
- Detección de cambios entre Wi-Fi y datos móviles.
- Detección de pérdida de conexión.
- Recuperación automática al recuperar Internet.
- Reintentos con backoff exponencial.
- Renovación de URLs de reproducción caducadas.
- Recuperación desde la última posición válida.
- Salto automático de pistas que no puedan reproducirse.
- Prevención de bucles infinitos de reintentos.
- Modo de ahorro de datos.
- Precarga únicamente mediante Wi-Fi como opción configurable.

Permite configurar la cantidad de canciones anticipadas para las fuentes compatibles.

No permitas que la precarga interfiera con la canción que se está reproduciendo.

Respeta las restricciones de almacenamiento y descarga de cada proveedor. No implementes mecanismos destinados a eludir DRM, restricciones de acceso o condiciones de uso.

Los archivos locales y contenidos autorizados deben poder reproducirse completamente sin conexión.

## 9. Buscador musical avanzado

Transforma el buscador actual en un sistema de búsqueda musical completo.

Incluir:

- Búsqueda de canciones.
- Búsqueda de artistas.
- Búsqueda de álbumes.
- Búsqueda de listas.
- Búsqueda dentro de la biblioteca.
- Búsqueda de archivos locales.
- Historial de búsquedas.
- Sugerencias.
- Autocompletado.
- Búsqueda por voz.
- Filtros avanzados.
- Paginación de resultados.
- Cancelación de búsquedas anteriores.
- Debounce para evitar solicitudes innecesarias.

Implementa una clasificación de resultados que priorice:

1. Canciones individuales.
2. Versiones oficiales de audio.
3. Resultados de artistas verificados, cuando exista información fiable.
4. Coincidencias exactas.
5. Versiones de estudio.
6. Resultados con metadatos musicales completos.

Permite filtrar:

- Videoclips.
- Conciertos completos.
- Actuaciones en directo.
- Covers.
- Remixes.
- Karaoke.
- Podcasts.
- Entrevistas.
- Recopilaciones.
- Álbumes completos.
- Versiones aceleradas o ralentizadas.
- Contenido no musical.

Conserva siempre los títulos originales en el modelo de datos, aunque se limpien visualmente.

No elimines resultados legítimos mediante filtros excesivamente agresivos.

## 10. Sistema de metadatos musicales

Crea una capa de normalización y enriquecimiento de metadatos.

Intenta identificar:

- Título real de la canción.
- Artista principal.
- Artistas colaboradores.
- Álbum.
- Año de lanzamiento.
- Género musical.
- Duración.
- Número de pista.
- Carátula.
- Identificadores musicales, cuando estén disponibles.

Valora integraciones con servicios como MusicBrainz, Cover Art Archive y LRCLIB, respetando sus políticas, límites de peticiones y licencias.

Utiliza caché para evitar solicitudes repetidas.

No inventes álbumes, géneros, fechas ni relaciones entre artistas cuando no exista información fiable.

Diferencia entre metadatos confirmados e inferidos.

## 11. Perfiles de artistas y álbumes

Implementa pantallas completas y funcionales de artistas.

Cada artista debe disponer, cuando existan datos suficientes, de:

- Imagen.
- Nombre.
- Biografía.
- Canciones populares.
- Discografía.
- Álbumes.
- Sencillos.
- Artistas similares.
- Radio del artista.
- Botón de seguir.
- Reproducción aleatoria.
- Estadísticas personales de escucha.

Cada álbum debe incluir:

- Portada.
- Artista.
- Año de publicación.
- Duración total.
- Lista ordenada de canciones.
- Reproducir álbum.
- Reproducción aleatoria.
- Guardar en biblioteca.
- Añadir a la cola.
- Añadir canciones a listas personales.

Evita utilizar simples resultados de búsqueda como si fueran discografías oficiales.

## 12. Sistema de recomendaciones personalizado

Desarrolla un motor de recomendaciones local que aprenda progresivamente del comportamiento del usuario.

Registra señales como:

- Tiempo real de escucha.
- Porcentaje de canción reproducida.
- Reproducciones completas.
- Canciones saltadas.
- Favoritos.
- Artistas seguidos.
- Canciones añadidas a listas.
- Reproducciones repetidas.
- Géneros preferidos.
- Horarios de escucha.
- Canciones marcadas como no deseadas.

No penalices automáticamente una canción por una interrupción de cobertura, llamada telefónica o error del reproductor.

Implementa puntuaciones ponderadas y decaimiento temporal para adaptar las recomendaciones a cambios en los gustos musicales.

Combina familiaridad y descubrimiento.

Evita recomendar continuamente las mismas canciones.

Permite bloquear canciones y artistas.

Añade una opción «¿Por qué se recomienda esta canción?» cuando exista una explicación útil.

Permite reiniciar o desactivar la personalización.

Todo el sistema debe funcionar sin enviar el historial personal a servidores externos innecesariamente.

## 13. Daily Mix y listas inteligentes

Crea listas dinámicas personalizadas:

- Tu Mix.
- Daily Mix 1.
- Daily Mix 2.
- Daily Mix 3.
- Mix por género.
- Mix por década.
- Mix por artista.
- Mix de descubrimiento.
- Redescubre tus favoritos.
- Tus canciones más escuchadas.
- Canciones olvidadas.
- Recién descubiertas.
- Mix semanal.

Agrupa las recomendaciones por afinidad musical.

Cada Daily Mix debe tener una identidad visual diferenciada y una portada generada a partir de sus carátulas.

Implementa renovación periódica sin modificar inesperadamente una cola que ya se esté reproduciendo.

Evita duplicados por identificador y, cuando sea fiable, por título, artista y duración.

### Filtro musical estricto

Las recomendaciones automáticas deben contener canciones individuales, no contenido audiovisual de larga duración.

Excluye por defecto conciertos completos, álbumes completos, recopilaciones, videoclips identificados, podcasts, entrevistas, karaoke y contenido no musical.

Utiliza una combinación de duración, título original, metadatos, tipo de contenido y fuente.

Establece inicialmente un rango configurable de entre 60 segundos y 10 minutos.

Permite excepciones para canciones legítimas cuya duración supere ese límite cuando existan metadatos fiables.

Prioriza versiones de audio oficiales.

Si no hay suficientes resultados válidos, no rellenes la lista con contenido que incumpla los filtros.

## 14. Biblioteca musical profesional

Organiza la biblioteca mediante pestañas y filtros:

- Favoritos.
- Listas.
- Artistas.
- Álbumes.
- Historial.
- Archivos locales.
- Contenido offline autorizado.

Implementa:

- Búsqueda interna.
- Ordenación por título.
- Ordenación por artista.
- Ordenación por fecha de incorporación.
- Ordenación por número de reproducciones.
- Ordenación por duración.
- Selección múltiple.
- Eliminación múltiple.
- Añadir múltiples canciones a listas.
- Detección de duplicados.
- Deshacer eliminaciones.
- Vista de cuadrícula.
- Vista de lista.
- Filtros persistentes.

## 15. Listas de reproducción avanzadas

Mejora completamente la gestión de listas.

Permite:

- Crear listas.
- Editar nombre y descripción.
- Personalizar portada.
- Generar portadas mediante mosaicos de carátulas.
- Reordenar canciones mediante drag and drop.
- Duplicar listas.
- Fusionar listas.
- Eliminar duplicados.
- Buscar canciones dentro de una lista.
- Reproducir en orden o aleatoriamente.
- Añadir a la cola.
- Compartir listas mediante formatos compatibles.
- Exportar e importar listas.
- Importar listas públicas de YouTube mediante mecanismos compatibles.
- Mostrar progreso de importación.
- Cancelar importaciones.
- Recuperar importaciones parcialmente fallidas.

Añade listas inteligentes basadas en reglas configurables.

## 16. Cola de reproducción

Crea una cola avanzada con:

- Canción actual destacada.
- Próximas canciones.
- Historial de la sesión.
- Reordenación mediante gestos.
- Eliminación individual y múltiple.
- Reproducir a continuación.
- Añadir al final.
- Vaciar cola.
- Guardar cola como lista.
- Restaurar cola anterior.
- Visualización del estado de precarga.
- Visualización de canciones no disponibles.
- Duración restante estimada.

La reproducción aleatoria debe evitar repetir canciones hasta completar razonablemente la cola.

Conserva el orden original para cuando se desactive el modo aleatorio.

## 17. Letras de canciones

Mejora la integración con LRCLIB y otros proveedores autorizados.

Implementa:

- Letras sincronizadas.
- Desplazamiento automático.
- Resaltado de la línea actual.
- Pulsar una línea para desplazarse al instante correspondiente.
- Modo pantalla completa.
- Tamaño de texto configurable.
- Ajuste manual de sincronización.
- Letras no sincronizadas como alternativa.
- Caché de letras cuando esté permitido.
- Búsqueda alternativa si no se encuentran resultados.

La interfaz debe adaptarse dinámicamente a los colores de la carátula.

No muestres letras inventadas ni incorrectamente asociadas a otra canción.

## 18. VicMusic Replay

Crea un apartado de estadísticas personales de nivel profesional.

Incluye:

- Minutos y horas reales de escucha.
- Canciones reproducidas.
- Canciones diferentes.
- Artistas escuchados.
- Álbumes escuchados.
- Artistas más escuchados.
- Canciones más escuchadas.
- Géneros favoritos.
- Horarios habituales.
- Días de mayor actividad.
- Rachas de escucha.
- Nuevos descubrimientos.
- Evolución de gustos musicales.

Añade filtros temporales:

- Hoy.
- Últimos 7 días.
- Últimos 30 días.
- Mes actual.
- Año actual.
- Histórico completo.
- Rango personalizado.

Implementa gráficos modernos, accesibles y fluidos.

Crea un resumen mensual y anual mediante tarjetas visuales compartibles.

Utiliza exclusivamente estadísticas reales registradas por la aplicación.

Evita contabilizar como escucha el tiempo durante pausas, errores o buffering.

## 19. Modo conducción

Diseña un modo conducción específico, independiente de Android Auto.

Debe incluir:

- Interfaz simplificada.
- Botones grandes.
- Contraste elevado.
- Título y artista claramente visibles.
- Reproducir y pausar.
- Canción anterior y siguiente.
- Favoritos.
- Radio inteligente.
- Acceso a listas preseleccionadas.
- Indicador de conectividad.
- Indicador de canciones preparadas.
- Estado de recuperación de conexión.

Minimiza las distracciones.

Las configuraciones complejas deben realizarse antes de iniciar la marcha o con el vehículo estacionado.

No fomentes interacciones prolongadas durante la conducción.

## 20. Integración con Android

Revisa y mejora:

- Android Auto.
- MediaLibraryService.
- MediaLibrarySession.
- MediaController.
- Controles multimedia del sistema.
- Notificaciones multimedia.
- Pantalla de bloqueo.
- Widgets.
- Bluetooth.
- Accesos directos del launcher.
- Archivos locales.
- Storage Access Framework.
- Restauración de reproducción.

Crea widgets en diferentes tamaños:

- 2x2.
- 4x1.
- 4x2.
- 4x4.

Los widgets deben mostrar información real y permitir controlar la reproducción.

Utiliza colores dinámicos cuando sea compatible.

Respeta los requisitos oficiales de Android Auto y no declares compatibilidad certificada sin haber realizado las pruebas correspondientes.

## 21. Archivos locales

Convierte VicMusic en un reproductor local completo.

Implementa:

- Importación de archivos.
- Selección de carpetas.
- Escaneo de biblioteca mediante APIs compatibles.
- Lectura de etiquetas musicales.
- Extracción de carátulas.
- Agrupación por artista y álbum.
- Detección de archivos eliminados.
- Actualización de biblioteca.
- Detección de duplicados.
- Compatibilidad con formatos soportados por el dispositivo y Media3.
- Reproducción completamente offline.

No solicites permisos de almacenamiento más amplios de los necesarios.

## 22. Ajustes y personalización

Organiza los ajustes en categorías.

### Apariencia

- Tema oscuro, claro y automático.
- Color de acento.
- Colores dinámicos.
- Tamaño de texto.
- Animaciones.
- Respuesta háptica.
- Personalización de inicio.

### Reproducción

- Calidad de audio.
- Crossfade.
- Gapless.
- Normalización de volumen.
- Ecualizador.
- Repetición.
- Comportamiento al conectar auriculares.
- Recuperación automática.

### Conectividad

- Tamaño del búfer.
- Precarga autorizada.
- Límite de caché.
- Uso de datos móviles.
- Modo ahorro de datos.
- Precarga solo mediante Wi-Fi.

### Recomendaciones

- Duración mínima y máxima.
- Excluir videoclips.
- Excluir directos.
- Excluir covers.
- Excluir remixes.
- Artistas bloqueados.
- Canciones bloqueadas.
- Nivel de descubrimiento.
- Reiniciar recomendaciones.

### Privacidad y almacenamiento

- Exportar datos.
- Importar datos.
- Eliminar historial.
- Eliminar estadísticas.
- Limpiar caché.
- Gestionar almacenamiento.
- Restablecer configuración.

### Información

- Versión instalada.
- Changelog.
- Licencias de terceros.
- Información del proyecto.
- Diagnóstico.
- Comprobar actualizaciones.

## 23. Copias de seguridad y restauración

Implementa un sistema robusto de exportación e importación.

Debe incluir:

- Favoritos.
- Listas.
- Historial.
- Estadísticas.
- Preferencias.
- Artistas seguidos.
- Canciones bloqueadas.
- Artistas bloqueados.
- Configuración de recomendaciones.
- Cola de reproducción.

Utiliza un formato versionado.

Valida los archivos antes de restaurarlos.

Permite elegir entre fusionar y reemplazar datos.

Evita duplicados.

Realiza una copia de seguridad previa a una restauración destructiva.

No exportes credenciales, secretos, permisos del sistema ni archivos musicales sin autorización.

Gestiona correctamente los archivos locales cuyas URI ya no sean accesibles.

## 24. Sistema de actualizaciones

Implementa, si existe un repositorio público configurado, un sistema de comprobación de versiones mediante GitHub Releases.

Debe mostrar:

- Versión instalada.
- Última versión disponible.
- Novedades.
- Tamaño de la actualización, cuando esté disponible.
- Enlace oficial de descarga.

Verifica la integridad y procedencia de las actualizaciones.

No instales APK automáticamente sin consentimiento.

No introduzcas una URL de repositorio ficticia.

## 25. Arquitectura profesional

Evalúa la arquitectura actual y refactoriza progresivamente hacia una estructura mantenible.

Utiliza cuando resulte apropiado:

- Clean Architecture.
- MVVM.
- Repository Pattern.
- Use Cases.
- StateFlow.
- Kotlin Coroutines.
- Structured Concurrency.
- Inyección de dependencias.
- Room.
- DataStore.
- Navigation Compose.
- Media3.
- WorkManager para tareas diferibles compatibles.

Separa responsabilidades entre:

- UI.
- Presentación.
- Dominio.
- Datos.
- Reproducción.
- Proveedores musicales.
- Persistencia.
- Recomendaciones.
- Estadísticas.
- Conectividad.
- Caché.

Evita concentrar toda la aplicación en `MainActivity.kt`.

Divide componentes y pantallas en archivos independientes.

Mantén interfaces claras para los proveedores musicales, de manera que puedan añadirse nuevas fuentes sin modificar toda la aplicación.

No realices una reescritura completa innecesaria que comprometa la estabilidad del proyecto.

## 26. Optimización de rendimiento

Analiza y optimiza:

- Tiempo de arranque.
- Consumo de RAM.
- Consumo de batería.
- Consumo de datos.
- Recomposiciones innecesarias de Compose.
- Carga de imágenes.
- Caché de imágenes.
- Operaciones de disco.
- Consultas a bases de datos.
- Solicitudes de red.
- Liberación de recursos.
- Memory leaks.
- Servicios en segundo plano.

Utiliza listas lazy, claves estables, paginación y estados correctamente modelados.

No bloquees el hilo principal.

Cancela operaciones que ya no sean necesarias.

Evita cargar simultáneamente todas las carátulas o metadatos de bibliotecas grandes.

Prioriza la reproducción de audio frente a tareas secundarias.

Evalúa Baseline Profiles y Macrobenchmark cuando aporten mejoras medibles.

## 27. Accesibilidad y adaptación

Implementa:

- Compatibilidad con TalkBack.
- Descripciones accesibles.
- Contraste adecuado.
- Escalado de fuentes.
- Objetivos táctiles de al menos 48 dp.
- Navegación mediante teclado cuando corresponda.
- Compatibilidad con diferentes densidades.
- Adaptación a tablets.
- Adaptación a orientación horizontal.
- Compatibilidad con dispositivos plegables.
- Respeto a las preferencias de reducción de movimiento.

Ninguna funcionalidad esencial debe depender exclusivamente del color.

## 28. Seguridad y privacidad

Revisa:

- Permisos Android.
- Componentes exportados.
- Acceso a servicios multimedia.
- Validación de URI.
- Validación de archivos importados.
- Gestión de conexiones HTTPS.
- Dependencias vulnerables.
- Protección de información sensible.
- Registros de depuración.
- Exposición de datos personales.

No almacenes secretos en el código fuente.

No incluyas sistemas de seguimiento publicitario.

No envíes información personal a terceros sin necesidad y consentimiento.

Limita las conexiones externas a las necesarias para las funcionalidades solicitadas.

## 29. Gestión profesional de errores

Implementa un sistema centralizado de errores.

Distingue entre:

- Falta de conexión.
- Error temporal del proveedor.
- Canción eliminada.
- Contenido no disponible.
- Restricciones de acceso.
- URL caducada.
- Error de decodificación.
- Error de almacenamiento.
- Error de permisos.
- Error desconocido.

Muestra mensajes comprensibles para el usuario.

Incluye acciones como reintentar, saltar canción o abrir configuración cuando proceda.

Evita mostrar stacktraces directamente en la interfaz.

Añade un apartado de diagnóstico que permita exportar registros técnicos anonimizados para facilitar la resolución de errores.

## 30. Compatibilidad y compilación Release

Revisa especialmente la compatibilidad entre:

- Gradle.
- Android Gradle Plugin.
- Kotlin.
- Jetpack Compose.
- JDK.
- Media3.
- NewPipeExtractor.
- Android SDK.

El proyecto VicMusic 2.1 ha presentado un error durante `lintVitalAnalyzeRelease`, relacionado con `AndroidLintWorkAction` y `LintClassLoaderBuildService`, mostrando el valor `25.0.4`.

Investiga la causa real mediante stacktrace y revisión de versiones.

No presupongas que se trata de un error del código de la aplicación ni que `25.0.4` identifica necesariamente la versión de Java.

No soluciones permanentemente el problema desactivando Lint.

Configura una combinación compatible de Gradle, AGP y JDK.

Mantén una compilación reproducible mediante Gradle Wrapper.

Comprueba:

- `assembleDebug`.
- `assembleRelease`.
- `bundleRelease`.
- Android Lint.
- Tests unitarios.
- Tests de instrumentación cuando exista un entorno disponible.

Revisa R8 y ProGuard antes de habilitar optimizaciones de Release.

No incluyas claves privadas ni contraseñas de firma.

## 31. Pruebas y control de calidad

Crea pruebas para las funcionalidades críticas.

Incluye escenarios como:

- Reproducción normal.
- Reproducción en segundo plano.
- Pérdida de cobertura.
- Recuperación de conexión.
- Cambio entre Wi-Fi y datos móviles.
- Cambio de canción.
- Títulos extremadamente largos.
- Pantallas pequeñas.
- Rotación de pantalla.
- Importación de listas grandes.
- Listas con duplicados.
- Restauración de copias de seguridad.
- Migración desde VicMusic 2.1.
- Reproducción local.
- Cierre y reapertura de la aplicación.
- Interrupciones por llamadas.
- Desconexión de auriculares.
- Filtros musicales.
- Daily Mix.
- Radio inteligente.
- Crossfade.
- Estadísticas.
- Android Auto.
- Widgets.

No declares una funcionalidad como probada si no se ha ejecutado realmente la prueba correspondiente.

## 32. Documentación

Actualiza completamente:

- README.md.
- CHANGELOG.md.
- Documentación de arquitectura.
- Requisitos de compilación.
- Instrucciones de instalación.
- Documentación de proveedores.
- Licencias de dependencias.
- Política de privacidad.
- Limitaciones conocidas.

Conserva el historial de todas las versiones desde VicMusic 1.0 hasta VicMusic 2.1.

Añade el changelog de VicMusic 3.0.

Documenta las decisiones técnicas relevantes.

No atribuyas al proyecto una licencia que no haya sido autorizada por su propietario.

## 33. Plan de ejecución

Realiza el trabajo en fases verificables:

**Fase 1:** auditoría del proyecto, dependencias, compilación y corrección de errores.

**Fase 2:** arquitectura, persistencia, servicios y estabilidad del reproductor.

**Fase 3:** sistema de diseño, navegación, inicio y reproductor premium.

**Fase 4:** búsqueda, metadatos, perfiles y biblioteca.

**Fase 5:** recomendaciones, Daily Mix y listas inteligentes.

**Fase 6:** conectividad, precarga, crossfade y reproducción offline autorizada.

**Fase 7:** estadísticas, Android Auto, widgets y personalización.

**Fase 8:** rendimiento, seguridad, accesibilidad y pruebas.

**Fase 9:** documentación y preparación de Release.

Compila y verifica cada fase antes de continuar con la siguiente siempre que el entorno lo permita.

No acumules decenas de cambios sin comprobar su compatibilidad.

Si una funcionalidad no puede implementarse correctamente debido a restricciones técnicas, legales o del proveedor, documenta el motivo y ofrece una alternativa legítima.

## 34. Entrega final

Entrega el proyecto completo de VicMusic 3.0, listo para abrir en Android Studio.

La entrega debe contener:

- Código fuente completo.
- Recursos gráficos.
- Iconos.
- Configuración Gradle.
- Gradle Wrapper.
- Manifest actualizado.
- Reglas R8 y ProGuard.
- Migraciones de datos.
- Tests.
- README.md.
- CHANGELOG.md.
- Documentación técnica.
- Informe de validación.
- Archivo ZIP del proyecto completo.

Actualiza `versionName` a `3.0` y utiliza un `versionCode` superior al de todas las versiones anteriores.

No entregues únicamente fragmentos de código.

No entregues una maqueta visual.

No entregues pseudocódigo.

No elimines funcionalidades existentes.

No declares implementadas funcionalidades incompletas.

Incluye un informe final que distinga claramente:

- Funcionalidades implementadas y verificadas.
- Funcionalidades implementadas pero pendientes de pruebas.
- Funcionalidades parciales.
- Funcionalidades pendientes.
- Errores conocidos.
- Decisiones técnicas.
- Resultados reales de compilación.

El resultado debe ser una aplicación musical estable, rápida, bonita, intuitiva, mantenible y con una identidad visual propia.

La calidad del producto final es más importante que la cantidad de funcionalidades añadidas. Prioriza siempre la estabilidad, la experiencia de usuario y la implementación real frente a la apariencia de haber completado todos los requisitos.