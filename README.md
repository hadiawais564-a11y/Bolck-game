# BLOCK BLAST MASTER

**BLOCK BLAST MASTER** is a complete 8x8 block puzzle game available both as a **Native Android (Kotlin + Jetpack Compose)** application and as an interactive **Web / Offline PWA**.

## Gameplay & Features

- **8x8 Square Grid**: Responsive touch drag-and-drop with thumb-lift offset, snap ghost previews, and highlighted impending line clears.
- **3-Piece Block Tray**: 33 non-rotatable polyomino shapes with automatic tray refilling and smart playability safeguards.
- **Line Clearing & Scoring**:
  - 1 point per cell placed
  - 1 line = 10 pts · 2 lines = 40 pts · 3 lines = 90 pts · 4 lines = 160 pts
  - Consecutive line-clear combo bonuses with multipliers up to **8x**
  - Floating score popups and **Good**, **Great**, **Excellent**, and **Amazing** messages
- **Complete Game Loop**: Splash screen, Main Menu with saved-session resume, Pause/Resume modal, automatic Game Over detection, and Play Again.
- **Offline Audio & Persistence**: Procedural audio synthesis for SFX and background music with independent mute toggles, plus automatic local persistence (`SharedPreferences` on Android / `localStorage` on Web).

## Native Android Project (`android/`)

```text
android/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/blockblastmaster/game/
        │   │   ├── MainActivity.kt
        │   │   ├── audio/SoundEngine.kt
        │   │   ├── engine/GameEngine.kt
        │   │   ├── storage/GameStorage.kt
        │   │   └── ui/
        │   │       ├── components/
        │   │       │   ├── BlockTile.kt
        │   │       │   ├── BlockTray.kt
        │   │       │   ├── GameBoard.kt
        │   │       │   ├── MenusAndModals.kt
        │   │       │   └── ScoreHeader.kt
        │   │       └── theme/Theme.kt
        │   └── res/
        └── test/java/com/blockblastmaster/game/
            └── GameEngineTest.kt
```

### Android Build Outputs

When built via Gradle (`test assembleDebug assembleRelease bundleRelease`):
- Debug APK: `public/downloads/block-blast-master-debug.apk`
- Signed Release APK: `public/downloads/block-blast-master-release.apk`
- Production Signed AAB: `public/downloads/block-blast-master-release.aab`

## Web / PWA Project (`src/`)

```text
src/
├── App.tsx
├── index.css
├── main.tsx
├── audio/soundEngine.ts
├── components/
│   ├── BlockTile.tsx
│   ├── BlockTray.tsx
│   ├── GameBoard.tsx
│   ├── GameOverModal.tsx
│   ├── MainMenu.tsx
│   ├── PWAInstallButton.tsx
│   ├── PauseModal.tsx
│   └── ScoreHeader.tsx
├── engine/gameEngine.ts
├── storage/gameStorage.ts
└── tests/gameEngine.test.ts
```
