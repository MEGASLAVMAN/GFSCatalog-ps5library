# Mega Transfer Online — app Android nativo

Este projeto é um **derivado do GarlicTransfer (port Android)** — https://github.com/earthonion/GarlicTransfer —
distribuído sob a **GNU GPL v3** (veja `LICENSE`). Os avisos de copyright dos arquivos originais foram mantidos.
Como derivado, o código-fonte completo deste app deve ser oferecido a quem receber o APK (GPL-3.0).

Acréscimos do Mega Transfer: aba **Mega** (WebView do site com os editores), nome/ícone/applicationId
(`com.megatransfer.nativeapp`) e ajustes de interface em `ui/GarlicApp.kt`, `ui/AppViewModel.kt` e
`ui/screens/MegaScreen.kt`.

## Como compilar (no seu PC)
1. JDK 17 + Android SDK (platform android-34, build-tools 34); crie `local.properties` com `sdk.dir=...`
2. `gradlew assembleDebug` — o APK sai em `app/build/outputs/apk/debug/`.
3. Para publicar: assine com a sua chave (`assembleRelease` + keystore).

## Limites conhecidos
- **Enviar save ao PS5 pelo celular** precisa de **root** na maioria dos aparelhos (portas 1004–1006).
  **Baixar** do PS5 não precisa.
- A aba Mega mostra o site; os editores continuam sendo os do site (não foram reescritos em Kotlin).
- Não foi compilado nem testado: eu não tenho o Android SDK aqui.
