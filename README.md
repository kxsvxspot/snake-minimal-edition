# Snake Minimal Edition

Kotlin + Jetpack Compose. Etapa 1 (v0.1.0).

## Obtener el APK
1. Crea un repositorio en GitHub y sube el **contenido** de este proyecto a la raíz
   (incluida la carpeta oculta `.github`).
2. Pestaña **Actions** → **Android APK** (se ejecuta con cada push, o con *Run workflow*).
3. Al terminar, descarga el artefacto `snake-minimal-debug-apk`, descomprímelo e instala
   `app-debug.apk` (permite "instalar apps desconocidas").

Desde el teléfono: sube el ZIP al repositorio (*Add file → Upload files*), abre un
Codespace (*Code → Codespaces*) y ejecuta:

    unzip -o snake-minimal-edition.zip && rm snake-minimal-edition.zip
    git add -A && git commit -m "Etapa 1" && git push

El APK debug se firma con una clave temporal de cada máquina: para instalar una
compilación nueva quizá tengas que desinstalar la anterior (se pierde el progreso).
La firma estable queda para una etapa posterior.

## Arquitectura
- `domain/`: reglas puras, sin Android, con pruebas unitarias.
- `data/`: persistencia con DataStore.
- `ui/`: Compose, ViewModels, temas y controles.

## Requisitos para compilar en local
JDK 17+, Android SDK 37, Android Studio compatible con AGP 9.5.

## Versiones
AGP 9.5.3 · Gradle 9.6.0 · Kotlin 2.4.21 · Compose BOM 2026.09.00 · minSdk 26

## Se guarda
Tema, tipo de control, récord, nivel máximo, partidas jugadas y comida total.
Una partida a medias no se restaura si Android cierra la app.
