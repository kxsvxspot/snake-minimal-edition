# Snake Minimal Edition 2.0

Kotlin + Jetpack Compose. `applicationId`: `com.snakeminimal.edition` · versión 2.0.0 (2) · Android 8.0+.

## Compilar con GitHub Actions
1. Sube el **contenido** del ZIP a la raíz del repositorio (incluida `.github`).
2. **Actions → Android APK** se ejecuta con cada push, o con *Run workflow*.
3. Descarga el artefacto **Snake-Minimal-Edition.apk** (es el APK directo) e instálalo.

Para reemplazar la versión 1 desde el teléfono: sube `snake-minimal-edition.zip` al repositorio,
abre un Codespace (*Code → Codespaces*) y ejecuta:

    unzip -o snake-minimal-edition.zip && rm snake-minimal-edition.zip
    git add -A && git commit -m "Version 2.0" && git push

**Instalación:** si tienes instalada la versión 1, desinstálala una vez (tenía otra firma).
Desde la 2.0 la firma de pruebas es fija (`app/debug.keystore`) y se puede actualizar sin
perder datos. Esa clave es pública para quien vea el repositorio: no la uses para publicar.

## Compilar en local
JDK 17+, Android SDK 37 y Gradle 9.6.0:

    ./gradlew :app:testDebugUnitTest :app:assembleDebug

APK: `app/build/outputs/apk/debug/app-debug.apk` (el workflow lo renombra).

## Arquitectura
- `domain/`: motor, economía, tienda y modelos. Sin Android, con pruebas.
- `data/`: DataStore.
- `ui/`: `menu`, `game`, `controls`, `shop`, `settings`, `i18n`, `theme`.

## Economía
- 1 moneda por comida.
- Premio al terminar (perder o ganar) con 5 comidas o más: 5 + 2 por nivel extra, máx. 25.
- 50 extra por llenar el tablero. Máximo 150 por partida.
- Abandonar o reiniciar conserva lo comido, sin premio final.
- Cada partida tiene un recibo: repetir el guardado no paga dos veces.

## Versiones
AGP 9.5.3 · Gradle 9.6.0 · Kotlin 2.4.21 · Compose BOM 2026.09.00
