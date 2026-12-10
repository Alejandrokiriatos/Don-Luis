# ROSARIUM — estudio visual del reproductor

## Objetivo y alcance

Definir una dirección para la pantalla Now Playing de ROSARIUM: minimalista, reconocible, cómoda en Android y con suficiente personalidad visual para que alguien quiera compartir una captura en WhatsApp. Este documento estudia patrones de interfaces existentes; no afirma que exista un diseño que guste a todas las personas.

## Referencias analizadas

- **Spotify:** destaca por la familiaridad de su estructura y por poner la canción y su portada en primer plano. Canvas añade visuales animados asociados a canciones; su sistema de compartir a Estado de WhatsApp genera una tarjeta con portada, título y enlace.
- **Apple Music:** referencia de acabado pulido, composición espaciosa y presentación elegante. El riesgo que se debe evitar es acumular demasiadas opciones visibles.
- **YouTube Music:** buen referente para hacer accesibles cola y letras como capas secundarias sin perder el foco de la canción.
- **Tidal:** referencia para una presentación oscura, sobria y centrada en la carátula.
- **Poweramp, Namida, Musicolet y otros reproductores locales:** en conversaciones de usuarios aparecen tanto la personalización de temas y skins como el atractivo de interfaces específicas. Es una señal cualitativa, no una medición representativa del mercado.

## Hallazgos que se repiten

1. **La portada lleva la emoción.** El color debe venir de la carátula; el resto de la interfaz debe acompañarla sin competir.
2. **La estructura del reproductor es familiar.** Portada grande, título/artista, barra de progreso, tiempo y controles principales. La familiaridad reduce aprendizaje y evita que el estilo perjudique el uso.
3. **Play/Pause es el centro funcional.** Debe destacar más que shuffle, repetir, cola, letras o salida de audio.
4. **La pantalla debe respirar.** Una fila de iconos secundarios basta; los paneles, etiquetas y botones repetidos añaden ruido sin aportar emoción.
5. **Compartir merece una intención visual propia.** Spotify ofrece una tarjeta para Estado de WhatsApp y Canvas añade una variante animada en otras superficies sociales. La presentación social ya forma parte de la experiencia musical.
6. **La estética no debe sacrificar accesibilidad.** Android recomienda áreas táctiles de al menos 48 dp y contraste legible.

## Dirección elegida: Quiet Cinema

- Fondo casi negro con un matiz ambiental derivado del color dominante de la portada.
- Una sola carátula cuadrada grande, esquinas suaves y sombra discreta.
- Tipografía clara con dos niveles: título fuerte y metadatos tranquilos.
- Barra fina de progreso; tiempos pequeños pero legibles.
- Controles con iconografía simple y áreas amplias; Play/Pause es el único control con alto protagonismo.
- Letras, cola y salida de audio abajo, en segundo plano.
- Marca ROSARIUM pequeña y consistente; nada de eslóganes grandes sobre la portada.
- Acceso visual a compartir, sin implementar todavía acciones.

## Por qué no se copia un solo competidor

Copiar Spotify haría que ROSARIUM pareciera un clon; imitar Apple Music podría dejar una pantalla demasiado contemplativa; llenar todo de gradientes o vidrio haría que envejeciera rápido. Se toman convenciones de uso de la categoría, no logotipos ni composiciones propietarias. La personalidad está en el tono cinematográfico, en cómo el color de la carátula tiñe suavemente el fondo y en una jerarquía más calmada.

## Lo que todavía no se puede afirmar

- No existe evidencia para decir que esta pantalla gustará literalmente a todo el mundo.
- Los comentarios de Reddit son opiniones espontáneas de una muestra pequeña y sesgada.
- Este estudio de escritorio no sustituye pruebas con usuarios ni pruebas en teléfonos Android de distintas dimensiones.
- El prototipo no se ha compilado dentro de ROSARIUM porque no tenemos acceso a ese repositorio ni a su configuración real de Gradle.

## Prueba recomendada antes de cerrar el diseño

Enseñar la misma pantalla a un grupo pequeño y variado de personas en teléfonos reales, sin explicar el diseño. Pedirles que localicen Play/Pause, siguiente, progreso y cola; después preguntar qué parte les gustaría capturar o compartir y qué elemento sobra. Revisar contraste, tamaño de portada, recorte de nombres largos y altura útil en pantallas pequeñas. Ajustar a partir de esas observaciones, no de los gustos personales del equipo.

## Fuentes consultadas

1. Music app UI: what 84 shipping music apps actually build — mobileappdesign, 19 Aug 2026: https://www.mobileappdesign.io/blog/music-app-ui — patrones recurrentes de reproductores publicados y jerarquía de Now Playing.
2. Apple Music vs Spotify — SoundGuys: https://www.soundguys.com/apple-music-vs-spotify-36833/ — comparación de claridad, organización y densidad percibida.
3. 4 Best Music Streaming Services — WIRED: https://www.wired.com/gallery/best-music-streaming-apps/ — evaluación editorial de Spotify y YouTube Music.
4. Your favorite / most aesthetic music player? — r/androidapps, Dec 2025: https://www.reddit.com/r/androidapps/comments/1peawre/your_favorite_most_aesthetic_music_player/ — conversación cualitativa sobre Poweramp, Namida, skins y preferencias estéticas; no es una encuesta.
5. Spotify: 10 Easy Ways to Share Your Soundtrack, updated 27 Jul 2026: https://newsroom.spotify.com/2025-11-07/share-spotify-music-whatsapp-instagram-tiktok/ — tarjeta visual para Estado de WhatsApp y otras formas de compartir.
6. Spotify for Artists: Canvas: https://artists.spotify.com/canvas — visuales cortos asociados a canciones y compartición social.
7. Android Accessibility Help: Touch target size: https://support.google.com/accessibility/android/answer/7101858 — guía de mínimo 48 dp para objetivos táctiles.
8. Android Developers: Material 3 in Compose: https://developer.android.com/develop/ui/compose/designsystems/material3 — paletas tonales, color dinámico y contraste.
9. Android Developers: Color for mobile design: https://developer.android.com/design/ui/mobile/guides/styles/color — evitar demasiados colores decorativos y mantener contraste.

---

Archivo visual: RosariumNowPlayingScreen.kt. Es una maqueta Compose solamente visual, sin Media3, MediaSession ni callbacks funcionales. El desarrollador deberá adaptar el paquete y conectar los datos y las acciones en el proyecto ROSARIUM original.