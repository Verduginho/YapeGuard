# YapeGuard Pro - Reglas ProGuard / R8 para compilación Release en Android Studio

# Mantener atributos necesarios para Kotlinx Serialization y corrutinas
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod
-dontnote kotlinx.serialization.AnnotationsKt

# Kotlinx Serialization: modelos de datos y serializers generados
-keep,includedescriptorclasses class com.example.data.**$$serializer { *; }
-keepclassmembers class com.example.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.example.data.** { *; }

# Supabase Kotlin SDK + Ktor + OkHttp
-keep class io.github.jan.supabase.** { *; }
-dontwarn io.github.jan.supabase.**
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.slf4j.**
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**

# WorkManager Workers y Servicios Android
-keep class com.example.service.** { *; }
