# Keep domain models, Room entities, and Retrofit/Gson DTOs for serialization and reflection
-keep class com.example.datmoccoffee.domain.model.** { *; }
-keep class com.example.datmoccoffee.data.local.entity.** { *; }
-keep class com.example.datmoccoffee.data.remote.dto.** { *; }
-keep interface com.example.datmoccoffee.data.remote.api.** { *; }

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.example.datmoccoffee.**$$serializer { *; }
-keepclassmembers class com.example.datmoccoffee.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.datmoccoffee.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Retrofit / OkHttp / Ktor / Supabase
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-dontwarn io.ktor.**
-dontwarn io.github.jan.supabase.**
-dontwarn org.slf4j.**
-keepattributes Signature, Exceptions
