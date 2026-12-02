# Paso a Voz (v1.0.0)

App Android nativa en **Java + Kotlin** (Jetpack Compose) para terapia del habla con
Comunicación Aumentativa y Alternativa (CAA/ACC). Basada en el diseño de Figma "Interfaz de dispositivo acc".

Logo: un globo de diálogo (la voz) con barras que suben como escalones (el paso). Sin emojis: la app usa íconos Material, fotos propias o la inicial de la palabra.

Pantallas: Bienvenida, Cuenta (opcional, local), Editar tarjetas (texto, emoji, foto y categoría), Teclado (lector de tarjetas), Emergencia, Categorías (tarjetas del color de su categoría),
Práctica (reto de hoy) y Ajustes (panel del terapeuta).

- Java: `data/*` (Card, Singleton CardRepository, CardCodec, ImageStore, AccountManager, UserPrefs) y `speech/SpeechManager`
- Kotlin: `PasoAVozViewModel` (MVVM + Observer), `MainActivity` y `ui/*`

## Ejecutar
Android Studio → File → Open → carpeta `PasoAVoz` → Gradle Sync → Run (Android 8.0+).

## .apk
Build → Build Bundle(s) / APK(s) → Build APK(s)  →  `app/build/outputs/apk/debug/app-debug.apk`
