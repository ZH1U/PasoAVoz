# Paso a Voz (v2.0.0)

App Android nativa en **Java + Kotlin** (Jetpack Compose) para terapia del habla con
Comunicación Aumentativa y Alternativa (CAA/ACC).
Esta app es una versión mejorada de VocaACC.

Logo: un globo de diálogo con barras que suben como escalones.

Pantallas: Bienvenida, Cuenta que es opcional para usuario normal y obligatoria para él terapeuta, Editar tarjetas (texto, emoji, foto y categoría), Teclado (lector de tarjetas), Emergencia, Categorías (tarjetas del color de su categoría), Práctica (reto de hoy) y Ajustes.

- Java: `data/*` (Card, Singleton CardRepository, CardCodec, ImageStore, AccountManager, UserPrefs) y `speech/SpeechManager`
- Kotlin: `PasoAVozViewModel` (MVVM + Observer), `MainActivity` y `ui/*`

## Ejecutar
Android Studio → File → Open → carpeta `PasoAVoz` → Gradle Sync → Run (Android 8.0+).

## .apk
Build → Build Bundle(s) / APK(s) → Build APK(s)  →  `app/build/outputs/apk/debug/app-debug.apk`
