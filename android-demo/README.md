# ROSARIUM Visual Preview

Standalone Android demo used only to evaluate the visual direction.

## Included
- Now Playing screen
- Share/WhatsApp Status visual preview
- Small bottom switch to move between the two visual presentations

## Explicitly not included
- No audio playback
- No Media3 or MediaSession
- No library, scanning, permissions, network, account, or storage integration
- The status screen is a design preview and does not publish or share anything

## Build
Run `gradle assembleDebug` from this directory with Android SDK 35 and JDK 17.

The installable debug APK is created at:
`app/build/outputs/apk/debug/app-debug.apk`


## Visual revision 0.2

The player now uses a tighter hierarchy, one consistent icon family, aligned transport controls, a softly raised play/pause button, and low-contrast secondary action surfaces. The cover accepts an injected `Painter` through the `artwork` parameter; this keeps album art replaceable by the host app.

A real Android emulator screenshot is captured by the workflow:
`.github/workflows/rosarium-emulator-preview.yml`

The workflow launches the preview on a Pixel 6 API 35 virtual device and uploads the screenshot as an Actions artifact. The screenshot render shared separately is a design reference; the Actions artifact is the actual emulator capture.
