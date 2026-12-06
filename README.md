# Traductor Teclado

Teclado Android nativo con traducción integrada y traducción contextual del portapapeles.

## Diseño
La interfaz sigue la referencia visual aprobada: fondo azul marino oscuro, selectores azules, área de texto con borde azul, tarjeta de resultado verde, controles redondeados y teclado QWERTY oscuro. La pantalla principal permite probar la traducción y activar el teclado del sistema.

## Funciones de esta base
- Servicio de teclado Android con `InputMethodService`.
- Modo de escritura traducida y modo de escritura normal.
- Traducción de la frase escrita al idioma de destino.
- Identificación del idioma del texto copiado y traducción al idioma opuesto del par configurado.
- Tarjeta de portapapeles dentro del teclado y botón para insertar la traducción.
- Selector de idiomas y opción para habilitar/deshabilitar la traducción automática del portapapeles.
- Google ML Kit Translation con modelos descargados bajo demanda.

## Tecnología y privacidad
Se integra Google ML Kit Translation, una API oficial de Google para traducción en el dispositivo. Utiliza modelos similares a los del modo sin conexión de Google Translate; no es una integración con la aplicación Google Translate ni con Google Cloud Translation API. Los modelos se descargan cuando se necesitan y, una vez descargados, la traducción se ejecuta en el teléfono.

La traducción de ML Kit requiere Android 6.0 (API 23) o superior y admite más de 50 idiomas. Los modelos pueden ocupar alrededor de 30 MB por idioma. La identificación del idioma también se realiza en el dispositivo. El lector del portapapeles solo se registra mientras el teclado está visible y la opción automática está activada.

## Compilar
Requisitos: Android SDK 35, JDK 17 y Gradle 8.9.
```bash
gradle assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`

## Activar
1. Instala el APK.
2. Abre Traductor Teclado y pulsa **Activar Traductor Teclado**.
3. Habilítalo en los ajustes de Android.
4. Regresa y pulsa **Seleccionar como teclado**.
5. Ábrelo desde WhatsApp, Telegram u otra aplicación.

Para traducir lo que escribes, mantén activo **Traducir** y escribe la frase. Al dejar de escribir durante aproximadamente 700 ms, el resultado aparece en la tarjeta verde. Pulsa **Insertar** o la tecla azul de acción para colocar la traducción en el campo del chat. Desactiva el modo **Traducir** para escribir directamente sin traducción. Para traducir lo que copias, copia un mensaje y abre el teclado; aparecerá una tarjeta con el original y la traducción cuando Android permita el acceso al portapapeles.

## Límites de esta primera versión
La fila de símbolos y los ajustes avanzados quedan para la siguiente iteración. Android y algunas aplicaciones pueden restringir el acceso al portapapeles según el foco y la versión del sistema; la app no intenta eludir esas protecciones.
