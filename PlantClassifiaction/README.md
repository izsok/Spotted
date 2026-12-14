# Spotted

Kotlin Multiplatform + Compose Multiplatform UI prototype (Android & iOS). UI and navigation only — no camera, ML model, or storage yet.

## Run
- **Android:** open this folder in Android Studio and run `composeApp`, or `./gradlew :composeApp:installDebug`.
- **iOS:** open `iosApp/iosApp.xcodeproj` in Xcode and run on a simulator (the build phase invokes Gradle to build the shared framework).

## Structure (`composeApp/src/commonMain/kotlin/com/spotted/app`)
- `App.kt` – root composable + state-based navigation (tabs, camera screen)
- `theme/` – pastel-green palette, typography, shapes
- `data/PlantData.kt` – static plant info (care tips, conditions)
- `ui/components/` – tab bar, cards, Canvas-drawn logo & plant icons
- `ui/screens/` – Home, Classify, Camera, Plants

## Extension hooks
- `App(onCapture = ...)` and `CameraScreen(onCapture = ...)` – no-op callbacks where camera capture / classification will connect.
- `ViewfinderPlaceholder` in `CameraScreen.kt` – replace with a real camera preview.
