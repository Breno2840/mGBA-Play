# mGBA-Play — Android nativo

Projeto Android independente da aplicação Tauri existente.

## Implementação atual

- Kotlin/Android com identificador `com.breno2840.mgbaplay`.
- Sem Tauri e sem WebView.
- Biblioteca JNI C++.
- CMake integra diretamente o núcleo mGBA deste repositório como biblioteca estática.
- Primeiro alvo ABI: `arm64-v8a`.
- Manifesto permite instalação em Android TV sem exigir touchscreen.
- Tela provisória em português para validar a criação/inicialização do core.

## Limites desta etapa

A inicialização do núcleo GBA é apenas um teste de integração. Ainda não há seletor de ROM, renderização de frames, áudio, controles, saves ou multiplayer. A interface provisória será substituída por Compose/Material 3 e SurfaceView depois de validar o build nativo.

## Compilação

Requer JDK 17, Android SDK 36, NDK e CMake 3.22.1. Abra a pasta `android-native/` no Android Studio. O Gradle Wrapper ainda não foi incluído.

Com Gradle instalado:

```bash
gradle -p android-native :app:assembleDebug
```

O APK deverá aparecer em `app/build/outputs/apk/debug/`.
