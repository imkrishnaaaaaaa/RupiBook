# RupiBook ProGuard Rules

# Keep Room entities and DAOs
-keep class com.rupibook.app.data.local.** { *; }

# Keep Supabase models
-keep class com.rupibook.app.data.remote.** { *; }

# Keep Kotlin serialization
-keep class kotlinx.serialization.** { *; }
-keep @kotlinx.serialization.Serializable class * {
    <fields>;
}

# Keep ML Kit
-keep class com.google.mlkit.** { *; }

# Keep CameraX
-keep class androidx.camera.** { *; }

# Keep WorkManager
-keep class androidx.work.** { *; }

# Keep Biometric
-keep class androidx.biometric.** { *; }

# Keep DataStore
-keep class androidx.datastore.** { *; }

# Keep Coil
-keep class io.coil-kt.** { *; }

# Keep Ktor
-keep class io.ktor.** { *; }

# Keep Supabase Kotlin SDK
-keep class io.github.jan_tennert.supabase.** { *; }

# Keep navigation
-keep class androidx.navigation.** { *; }

# Keep Compose
-keep class androidx.compose.** { *; }

# Keep Kotlin coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep OkHttp
-keep class okhttp3.** { *; }
-keep class okio.** { *; }

# Keep Kotlinx datetime
-keep class kotlinx.datetime.** { *; }

# Keep Room runtime
-keep class androidx.room.** { *; }

# Keep lifecycle
-keep class androidx.lifecycle.** { *; }

# Keep ViewModel
-keep class androidx.lifecycle.ViewModel { *; }
-keep class * extends androidx.lifecycle.ViewModel { *; }

# Keep SavedStateHandle
-keep class androidx.lifecycle.SavedStateHandle { *; }

# Prevent obfuscation of R class
-keep class com.rupibook.app.R { *; }
-keep class com.rupibook.app.R$* { *; }

# Keep enum values
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep Parcelable
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Keep @Keep annotations
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}