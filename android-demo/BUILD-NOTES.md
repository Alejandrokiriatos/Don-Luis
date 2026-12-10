# Build notes

The GitHub Actions workflow uses the Ubuntu runner's preinstalled Android SDK at /usr/local/lib/android/sdk.
Required components: Android platform 35 and Build Tools 35.0.0.
JDK 17 and Gradle 8.9 are configured by the workflow.
The APK is a debug-signed visual concept for review only.
