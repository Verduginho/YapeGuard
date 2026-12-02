# YapeGuard Pro — Guía para Exportar y Compilar en Android Studio

Este proyecto está configurado para exportarse (ZIP o GitHub) y compilar directamente en **Android Studio** sin pasos manuales de firma en modo Debug.

## 1. Requisitos recomendados en Android Studio
- **Android Studio:** Versión reciente compatible con **Android Gradle Plugin 9.1.1** y **Gradle 9.3.1**.
- **Gradle JDK:** **JDK 17 o JDK 21** (*Settings / Preferences → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK*).
- **Android SDK:** Plataforma **Android API 36 (minor 1)** instalada desde *SDK Manager*.

## 2. Configurar credenciales de Supabase en local (`.env`)
El proyecto usa el plugin `secrets-gradle-plugin` leyendo `.env` (con respaldo automático en `.env.example` para que compile de inmediato).

1. En la carpeta raíz del proyecto, crea un archivo llamado `.env` copiando el contenido de `.env.example`.
2. Reemplaza los valores con tu proyecto de Supabase (sin comillas):
   ```properties
   SUPABASE_URL=https://TU_PROYECTO.supabase.co
   SUPABASE_ANON_KEY=TU_ANON_KEY_PUBLICA
   ```
3. El archivo `.env` está en `.gitignore` para no subir credenciales al repositorio.
4. En tu proyecto de Supabase, ejecuta el script `supabase_schema.sql` en el **SQL Editor** para crear/actualizar todas las tablas, funciones RPC y columnas `tts_*`.

## 3. Abrir y compilar en Android Studio
1. Abre la carpeta raíz del proyecto con **File → Open**.
2. Espera a que finalice **Gradle Sync** (Android Studio descargará Gradle `9.3.1` automáticamente usando `gradle/wrapper/gradle-wrapper.properties`).
3. Presiona **Run (▶)** o ejecuta **Build → Make Project**:
   - Si el archivo `debug.keystore` no existe en tu computadora tras exportar, la tarea automática `ensureDebugKeystore` lo restaurará desde `debug.keystore.base64` antes de firmar el APK Debug.

## 4. Generar APK / AAB de Producción (Release)
- Usa **Build → Generate Signed App Bundle / APK...** en Android Studio seleccionando tu propio keystore de producción, o define las variables de entorno `KEYSTORE_PATH`, `STORE_PASSWORD` y `KEY_PASSWORD` antes de ejecutar `:app:assembleRelease` / `:app:bundleRelease`.
- `app/proguard-rules.pro` ya incluye las reglas de R8/ProGuard necesarias para Kotlinx Serialization, Supabase, Ktor y WorkManager en caso de activar `isMinifyEnabled = true`.
