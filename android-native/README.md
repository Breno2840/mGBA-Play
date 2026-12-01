# mGBA-Play — Android nativo

## Estado desta etapa

- Projeto Gradle/Kotlin separado em `android-native/`.
- Identificador: `com.breno2840.mgbaplay`.
- Sem Tauri e sem WebView.
- JNI smoke test para validar o carregamento da biblioteca C++.
- ABI inicial: `arm64-v8a`.
- Android TV é um destino opcional; touchscreen e gamepad não são requisitos obrigatórios.

**Ainda não é um emulador funcional:** o núcleo mGBA não está ligado nesta etapa. A tela informa esse estado. O próximo passo é integrar o CMake do núcleo, confirmar o target real da biblioteca e resolver as opções/dependências do NDK antes de criar a API de emulação.

## Compilação

Abra esta pasta no Android Studio com JDK 17, Android SDK 36, NDK e CMake 3.22.1 instalados. O projeto ainda não inclui Gradle Wrapper próprio.

Com Gradle instalado:

```bash
gradle -p android-native :app:assembleDebug
```

O APK de teste deverá ser gerado em `android-native/app/build/outputs/apk/debug/`.
