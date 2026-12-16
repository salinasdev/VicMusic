<div align="center">

# VicMusic

**Tu música, a tu manera.**

[![GitHub Releases](https://img.shields.io/github/v/release/salinasdev/VicMusic?label=GitHub%20Release)](https://github.com/salinasdev/VicMusic/releases)
[![Issues](https://img.shields.io/github/issues/salinasdev/VicMusic)](https://github.com/salinasdev/VicMusic/issues)

![Versión](https://img.shields.io/badge/versi%C3%B3n-3.6.1-22c55e) ![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84) ![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF)

</div>

**VicMusic** es un reproductor de música y podcasts para Android desarrollado en Kotlin y Jetpack Compose, orientado a la escucha personalizada, la gestión de bibliotecas locales y la reproducción en segundo plano.

La aplicación evoluciona desde un MVP basado en YouTube hasta un reproductor con radio inteligente, recomendaciones, letras, integración con Android y precarga temporal de contenido autorizado. No requiere una cuenta propia ni un servidor de VicMusic.

## Funcionalidades actuales

- **Fuentes:** búsqueda en YouTube y SoundCloud mediante NewPipeExtractor, Piped opcional y archivos de audio locales.
- **Reproductor:** minirreproductor, pantalla completa, cola editable, reproducción aleatoria, repetición, avance, retroceso, pausa, parada y volumen.
- **Biblioteca:** favoritos, historial, creación y edición de listas e importación de listas públicas de YouTube.
- **Personalización:** Daily Mix, radio inteligente, descubrimiento de artistas y álbumes, limpieza de títulos y filtros de búsqueda.
- **Audio:** selección de calidad relativa, ecualizador por presets, temporizador y letras mediante LRCLIB.
- **Android:** reproducción en segundo plano, notificación multimedia, controles de pantalla de bloqueo, widget y soporte inicial de Android Auto.
- **Conducción:** interfaz simplificada, búfer ampliado, precarga autorizada y recuperación ante errores de conexión.
- **VicMusic Replay:** tiempo de escucha y estadísticas acumuladas de canciones y artistas.
- **Interfaz:** temas claro, oscuro y automático, inicio personalizado, Explorar, widget minimalista con carátula y sección Acerca de.
- **Copias de seguridad:** exportación y restauración local de favoritos, historial y listas en JSON.
- **Filtro musical:** exclusión heurística de conciertos, álbumes completos, videoclips identificados y otros contenidos no deseados en recomendaciones automáticas.

## Podcasts

- Búsqueda en Apple Podcasts (España y Estados Unidos) y YouTube, con filtros por fuente.
- Importación de RSS, listas y canales públicos de YouTube, incluidos enlaces `/streams` para seguir solo directos.
- Suscripciones, catálogo local, episodios pendientes y continuación de escucha.
- Progreso persistente por episodio, marcadores, velocidad de 0,5× a 3×, saltos de 15/30 segundos y temporizador.
- Miniaturas individuales, duración cuando está disponible y barras de progreso.
- Descarga de audio RSS autorizado para escuchar sin conexión; no se admite descarga de YouTube.
- Actualización periódica mediante WorkManager y manual desde la biblioteca.

### Seguir los directos de un canal

1. Abre **Podcasts** y pega la URL del canal terminada en `/streams`, por ejemplo `https://www.youtube.com/@SoyMotor/streams`.
2. Pulsa **Buscar / importar enlace** y después **Seguir**. También puedes usar **Solo directos** desde un canal compatible.
3. Selecciona un episodio para escucharlo. El progreso se conserva localmente.

La consulta de YouTube está limitada a 60 episodios para reducir la carga. Los títulos se solicitan con configuración regional española, pero dependen de los metadatos devueltos por YouTube. Los directos activos y finalizados dependen de la compatibilidad del extractor. iVoox solo es compatible mediante RSS accesible; no existe integración nativa con su catálogo.

## Descargas y enlaces

- [Descargar APK desde GitHub Releases](https://github.com/salinasdev/VicMusic/releases) (si hay un APK publicado).
- [Código fuente](https://github.com/salinasdev/VicMusic)
- [Reportar errores o proponer mejoras](https://github.com/salinasdev/VicMusic/issues)

## Requisitos y tecnologías

| Componente | Versión |
| --- | --- |
| Android mínimo | 7.0 (API 24) |
| compileSdk / targetSdk | 35 |
| JDK | 17 |
| Gradle | 8.9 |
| Android Gradle Plugin | 8.7.3 |
| Kotlin | 2.0.21 |
| Compose BOM | 2024.12.01 |
| Media3 / ExoPlayer | 1.5.1 |
| NewPipeExtractor | v0.26.5 |
| OkHttp | 4.12.0 |
| Coil | 2.7.0 |
| WorkManager | 2.10.0 |
| applicationId | `com.vicmusic.app` |
| versionName / versionCode | 3.6.1 / 23 |

## Compilación e instalación

Para instalar una release publicada, descarga su APK desde GitHub y autoriza la instalación desde esa fuente si Android lo solicita. Para compilar desde el código fuente:

1. Descomprime el proyecto y abre la carpeta `VicMusic` en Android Studio Ladybug o posterior.
2. Configura JDK 17 e instala Android SDK 35.
3. El ZIP 3.6.1 no incluye Gradle Wrapper. Utiliza una instalación de Gradle 8.9 y ejecuta desde la raíz; después sincroniza el proyecto:

   ```bash
   gradle wrapper --gradle-version 8.9
   ```

4. Compila desde Android Studio o ejecuta:

   ```bash
   # Windows
   gradlew.bat assembleDebug

   # Linux / macOS
   ./gradlew assembleDebug
   ```

5. El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.

Para generar un APK firmado, selecciona **Build → Generate Signed Bundle / APK → APK → release** en Android Studio y utiliza tu clave de firma. No publiques el keystore ni sus contraseñas. Para diagnosticar errores de Lint, ejecuta `./gradlew :app:lintVitalAnalyzeRelease --stacktrace` (en Windows, `gradlew.bat`); evita desactivar Lint como solución definitiva.

Para actualizar una instalación existente sin perder datos, utiliza el mismo identificador de aplicación y la misma clave de firma. No desinstales la versión anterior; realiza una copia de seguridad antes de actualizar.

Desde la versión 1.2 no es necesaria una clave de YouTube Data API para la búsqueda principal. Piped es opcional: si se utiliza, configura una URL HTTPS de una API compatible, no la URL de su interfaz web.

## Historial de versiones (changelog)

### 3.6.1 — YouTube Live Podcasts
- Prioridad de la pestaña de directos, importación de enlaces `/streams` y opción Solo directos.
- Conservación de miniaturas, duración y progreso; límite de 60 episodios.

### 3.6 — Podcast Experience UI
- Tarjetas de episodios con miniaturas, duración y progreso; carátula alternativa del podcast.
- Configuración regional española de NewPipeExtractor.

### 3.5.2 — Compilation Hotfix
- Corrección de tipos MediaSession en CarLibrary y de sintaxis en Podcasts.

### 3.5.1 — Podcast Stability
- Límite de 60 episodios por consulta y 12 en cola; almacenamiento por lotes e identificadores reutilizados.
- Reducción de lecturas repetitivas, separación del historial musical e indicador de carga y reintento.

### 3.5 — Podcast Discovery
- Búsqueda e importación de canales y listas de YouTube; filtros por fuente y caché del catálogo.
- Mensajes de error simplificados y ajuste de navegación inferior.
- Excepción HTTP limitada al dominio legado de El Club Vintage, sin desactivar la validación TLS.

### 3.4.1 — Hotfix de Kotlin
- Corrección de visibilidad de las funciones de podcasts que exponían tipos internos.

### 3.4 — Multi-Source Podcasts
- Búsqueda Apple Podcasts ES/US y listas de YouTube, identificación de fuentes y deduplicación por URL.
- Progreso individual de episodios de YouTube; sin descarga offline de esta fuente.

### 3.3 — Podcast Experience
- Biblioteca de podcasts, suscripciones RSS, búsqueda Apple Podcasts, progreso persistente y continuación de escucha.
- Controles específicos, marcadores, temporizador, descargas RSS y sincronización periódica.

### 3.2 — Acerca de VicMusic
- Nuevo diálogo en Ajustes con logotipo, versión instalada obtenida dinámicamente y autor `salinasdev`.
- Accesos al repositorio, releases e incidencias de GitHub.
- VersionCode 15.

### 3.1 — Minimal Widget
- Widget oscuro redimensionable en anchura, con esquinas redondeadas e iconos vectoriales.
- Carátula de la pista actual, con logotipo de respaldo.
- Título y artista compactos, controles anterior, reproducción/pausa y siguiente.
- Acceso a la aplicación desde la información musical.
- VersionCode 14.

### 3.0 — Professional Experience (Preview)
- Rediseño de inicio y reproductor con paleta esmeralda, degradados y carruseles.
- Temas claro, oscuro y automático; saludo según la hora y minirreproductor renovado.
- Sección Explorar, artistas seguidos y mezclas basadas en historial y favoritos.
- Búsqueda y ordenación de biblioteca, filtro musical opcional y bloqueo de canciones en recomendaciones.
- Perfiles y recomendaciones todavía básicos; no constituyen un catálogo verificado.
- VersionCode 13. El alcance completo previsto se recoge en `ROADMAP-3.0.md`.

### 2.1 — Filtro musical inteligente
- Filtro de duración entre 60 y 600 segundos para Daily Mix, Tu mix, radio y continuación automática.
- Exclusión por título de conciertos, álbumes completos, recopilaciones, videoclips oficiales identificados, directos, karaoke, entrevistas y podcasts.
- Se consulta la duración de pistas antiguas sin ese dato; se omiten las que no puedan verificarse.
- Búsquedas de respaldo orientadas a Official Audio.
- La búsqueda manual y las listas personales no quedan sujetas al filtro.
- Limitación: puede excluir canciones legítimas largas o admitir vídeos sin identificar.

### 2.0 — Personal Music Experience
- Descubrimiento de artistas y álbumes mediante búsquedas relacionadas, sin discografías oficiales verificadas.
- Daily Mix basado en favoritos, historial y tiempo de escucha, con continuación mediante radio inteligente.
- Buscador con filtros por tipo mediante términos de búsqueda y limpieza visual de títulos.
- Importación de listas públicas de YouTube, hasta 500 pistas o 10 páginas, con deduplicación por ID.
- Modo conducción con controles grandes, independiente de Android Auto.
- Recuperación de reproducción al regresar la conexión; hasta tres reintentos ante errores persistentes y salto de pista si procede.
- VicMusic Replay: estadísticas acumuladas registradas en intervalos de cinco segundos de escucha efectiva desde el servicio.
- Rediseño de inicio con accesos a Mix, Replay, conducción, favoritos y recientes.

### 1.9 — Reproductor adaptable
- Título limitado a dos líneas y artista a una.
- Carátula limitada a 240 dp.
- Controles principales anclados abajo y opciones secundarias desplazables.
- Ocultación de navegación general en el reproductor expandido.

### 1.8 — Smart Preload
- Búfer objetivo de hasta 180 segundos.
- Precarga de las tres próximas pistas autorizadas según el orden de reproducción, incluido aleatorio.
- Límites de 24 MiB por pista y 120 MiB por sesión; solo se utilizan archivos completos.
- Limpieza temporal al finalizar o reiniciar el servicio; al alcanzar el límite se suspende la precarga.
- Puede utilizar datos móviles. No garantiza reproducción continua sin cobertura.

### 1.7 — Integración Android
- Migración a MediaLibraryService y soporte inicial de Android Auto: favoritos, recientes, listas y audio local.
- Widget con anterior, reproducción/pausa y siguiente.
- Importación de archivos locales mediante selector de documentos y permisos persistentes, sin copiar el audio.
- Exportación y restauración JSON con fusión de favoritos, historial y listas por identificador.
- Las copias no incluyen audio, ajustes ni permisos locales; las referencias locales no se restauran.

### 1.6 — Experiencia de audio
- Letras mediante LRCLIB, incluidas letras sincronizadas cuando están disponibles.
- Ecualizador por presets, sujeto a compatibilidad del dispositivo.
- Selección de calidad según streams disponibles, aplicada en la siguiente resolución.
- Temporizador de apagado gestionado por el servicio.
- Ocultación del teclado al buscar y eliminación individual o completa de recientes.

### 1.5 — Radio inteligente
- Inicio de radio desde una canción o el reproductor completo.
- Recomendaciones de NewPipe y búsquedas por artista como respaldo.
- Ampliación automática de la cola cuando quedan tres pistas o menos, hasta 20 por lote.
- Prevención de IDs repetidos durante la sesión y reintento tras 30 segundos si no hay resultados.
- La radio conserva la cola generada al desactivarse; no la amplía mientras está en pausa, repetición o aleatorio.

### 1.4 — Biblioteca e identidad visual
- Creación de listas vacías, renombrado, eliminación y retirada de canciones.
- Menú contextual para añadir pistas a listas o cola.
- Reproducción completa y aleatoria de favoritos y listas.
- Nuevo icono vectorial, logo en cabecera y splash para Android 12 o superior.

### 1.3 — Reproductor completo
- Pantalla de reproducción ampliada desde el minirreproductor.
- Controles de reproducción, volumen, favoritos y cola editable.
- Búsqueda automática desde tres caracteres con retardo y caché en memoria.
- Guardado de última cola y posición mientras la interfaz está activa.
- Autoplay inicial basado en artista y acceso a mix.

### 1.2 — Nuevas fuentes y segundo plano
- Incorporación de NewPipeExtractor para YouTube y SoundCloud.
- Piped pasa a ser opcional.
- Media3 MediaSessionService gestiona reproductor, cola y notificación multimedia.
- Audio progresivo HTTPS, sin implementación de evasión de autenticación.
- Reproducción en segundo plano y controles multimedia del sistema.

### 1.1 — Audio
- Sustitución del iframe por reproducción de audio mediante Media3 y una API Piped configurable.
- Búsqueda musical y resolución de streams a través de Piped.
- Conservación de favoritos, historial y listas locales.
- Todavía sin servicio multimedia de segundo plano.

### 1.0 — MVP
- Primera aplicación Android con búsqueda mediante YouTube Data API v3.
- Reproductor iframe oficial visible con controles y publicidad del proveedor.
- Miniaturas, anterior/siguiente manual, favoritos, historial y listas locales.
- Configuración de clave API; sin extracción de audio ni reproducción garantizada en segundo plano.

## Precarga y escucha sin cobertura

La precarga solo debe habilitarse mediante «Permitir precarga (contenido autorizado)» cuando exista autorización para almacenar ese audio. No se presupone permiso para YouTube o SoundCloud. El búfer y la recuperación de conexión ayudan a reducir interrupciones, pero no garantizan continuidad indefinida. Los archivos locales son la opción independiente de Internet.

## Limitaciones y estado de validación

- Las fuentes externas pueden cambiar o dejar de funcionar; algunos streams requieren formatos o autenticación no compatibles.
- Las letras y las recomendaciones son aproximadas; los perfiles y filtros de búsqueda no constituyen un catálogo musical verificado.
- Android Auto no está certificado. Una APK instalada manualmente puede requerir fuentes desconocidas en los ajustes de desarrollador; probar con DHU o vehículo estacionado.
- Replay ofrece estadísticas acumuladas, no informes mensuales o anuales.
- El historial y la persistencia de cola tienen limitaciones ligadas al ciclo de vida de la interfaz.
- La versión 3.6.1 se documenta a partir del código fuente y los README históricos. No se ha compilado ni probado en dispositivo en esta revisión. El error histórico de Lint en Release no se ha reproducido ni se ha confirmado su resolución.

- La reproducción de El Club Vintage depende de la disponibilidad de su RSS y audio originales. La excepción HTTP no garantiza que estén disponibles.
- La paginación completa, las notificaciones de nuevos episodios y las descargas persistentes en segundo plano siguen pendientes. Las copias de seguridad musicales no garantizan incluir el progreso de podcasts.

## Hoja de ruta

- Paginación de episodios, notificaciones de nuevos podcasts y descargas persistentes.
- Ampliación de fuentes de podcasts y validación de directos y Android Auto.
- Crossfade real y normalización de volumen.
- Catálogo de artistas y álbumes más preciso.
- Recomendaciones con feedback explícito y detección de versiones duplicadas.
- Indicador de precarga y gestión más flexible de almacenamiento.
- Estadísticas mensuales y anuales de Replay.
- Ampliar la búsqueda y ordenación de biblioteca a todas las vistas.
- Migración progresiva a Room, widgets adicionales y comprobación de actualizaciones desde GitHub.
- Pruebas de regresión, conectividad, Android Auto y reproducción en segundo plano.

## Dependencias, privacidad y licencias

- [NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor): GPL-3.0-or-later; revisar las obligaciones de distribución del código y del APK.
- [AndroidX Media3](https://developer.android.com/media/media3)
- [Jetpack Compose](https://developer.android.com/compose)
- [LRCLIB](https://lrclib.net/)
- [Piped](https://github.com/TeamPiped/Piped)

Los datos de biblioteca y el progreso de podcasts se guardan localmente. Las consultas de podcasts se envían a Apple Podcasts, YouTube y los servidores RSS correspondientes. Las conexiones HTTP de fuentes antiguas no ofrecen cifrado en tránsito. Las búsquedas y solicitudes de reproducción se transmiten a las fuentes correspondientes; un operador de Piped puede conocer dichas solicitudes. El acceso y almacenamiento de contenidos están sujetos a los derechos y condiciones de cada proveedor. La ausencia de publicidad propia no garantiza ausencia de publicidad integrada en contenido externo.

La licencia propia del proyecto no se ha especificado en este README. Debe definirse de forma compatible con las dependencias antes de distribuirlo.

## Autor y colaboración

Desarrollado por [salinasdev](https://github.com/salinasdev). Las sugerencias y los informes de errores son bienvenidos en [GitHub Issues](https://github.com/salinasdev/VicMusic/issues). Incluye versión de la app, versión de Android, pasos para reproducir el problema y registros anonimizados si están disponibles.
