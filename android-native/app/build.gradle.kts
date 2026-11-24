plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.android)
  alias(libs.plugins.kotlin.serialization)
  id("org.jetbrains.kotlin.kapt")
}

android {
  namespace = "com.rupibook.app"
  compileSdk = 34

  defaultConfig {
    applicationId = "com.rupibook.native"
    minSdk = 26
    targetSdk = 34
    versionCode = 1
    versionName = "1.0.0"
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    vectorDrawables.useSupportLibrary = true
    buildConfigField("String", "SUPABASE_URL", "\"https://isqvbtclykhixguxtlkd.supabase.co\"")
    buildConfigField("String", "SUPABASE_ANON_KEY", "\"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImlzcXZidGNseWtoaXhndXh0bGtkIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODc0NzAxODQsImV4cCI6MjEwMzA0NjE4NH0.qxAoDs4k9V3n7o-4kRHyT3GJbA7yYQ2bbeju3kmMnlM\"")
    kapt {
      arguments {
        arg("room.schemaLocation", "$projectDir/schemas")
        arg("room.incremental", "true")
      }
      javacOptions {
        option("-source", "1.8")
        option("-target", "1.8")
        option("--add-exports=jdk.compiler/com.sun.tools.javac.main=ALL-UNNAMED")
        option("--add-exports=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED")
        option("--add-exports=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED")
        option("--add-exports=jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED")
        option("--add-exports=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED")
        option("--add-opens=java.base/java.lang=ALL-UNNAMED")
      }
    }
  }

  buildFeatures {
    buildConfig = true
    compose = true
  }

  composeOptions {
    kotlinCompilerExtensionVersion = "1.4.8"
  }

  packagingOptions {
    resources.excludes += listOf("META-INF/*.kotlin_module")
  }

  namespace = "com.rupibook.app"

  tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    kotlinOptions {
      jvmTarget = "1.8"
      freeCompilerArgs += listOf("-opt-in=kotlin.RequiresOptIn")
    }
  }
}

dependencies {
  // Explicit versions (bypassing version catalog for now)
  val composeBomVersion = "2023.10.00"

  // Force kotlin-stdlib 1.8.22 everywhere (Ktor 2.3.7 and Compose 1.4.x compatible)
  configurations.all {
    resolutionStrategy.eachDependency {
      if (requested.group == "org.jetbrains.kotlin" && requested.name.startsWith("kotlin-")) {
        useVersion("1.8.22")
        because("Kotlin 1.8.22 required for Compose Compiler 1.4.8 and KAPT with JDK 17")
      }
    }
  }
  val roomVersion = "2.5.2"
  val ktorVersion = "2.3.7"
  val kotlinxCoroutinesVersion = "1.7.3"
  val kotlinxSerializationVersion = "1.5.1"
  val kotlinxDatetimeVersion = "0.5.0"
  val lifecycleVersion = "2.7.0"
  val workManagerVersion = "2.9.0"
  val mlkitTextRecognitionVersion = "16.0.0"
  val cameraXVersion = "1.3.1"
  val coilVersion = "2.5.0"
  val biometricVersion = "1.2.0-alpha03"
  val securityCryptoVersion = "1.1.0-alpha05"
  val datastoreVersion = "1.1.1"
  val browserVersion = "1.6.0"
  val navigationComposeVersion = "2.7.6"
  val material3Version = "1.2.1"
  val coreKtxVersion = "1.12.0"
  val activityComposeVersion = "1.8.2"
  val appcompatVersion = "1.6.1"
  val kotlinxCoroutinesPlayServicesVersion = "1.6.4"

  // Use explicit Compose versions (no BOM) - Kotlin 1.8.22 compatible
  val composeCompilerVersion = "1.4.8"
  val composeUiVersion = "1.4.3"
  val composeMaterial3Version = "1.1.2"
  val composeMaterialVersion = "1.4.3"
  val composeRuntimeVersion = "1.4.3"

  // Android & Core
  implementation("androidx.core:core-ktx:$coreKtxVersion")
  implementation("androidx.appcompat:appcompat:$appcompatVersion")
  implementation("androidx.activity:activity-compose:$activityComposeVersion")
  implementation("androidx.lifecycle:lifecycle-runtime-ktx:$lifecycleVersion")
  implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycleVersion")
  implementation("androidx.lifecycle:lifecycle-process:$lifecycleVersion")

  // Compose (explicit versions - Kotlin 1.8.22 compatible)
  implementation("androidx.compose.ui:ui:$composeUiVersion")
  implementation("androidx.compose.ui:ui-graphics:$composeUiVersion")
  implementation("androidx.compose.ui:ui-text:$composeUiVersion")
  implementation("androidx.compose.material3:material3:$composeMaterial3Version")
  implementation("androidx.compose.material:material:$composeMaterialVersion")
  implementation("androidx.compose.runtime:runtime:$composeRuntimeVersion")
  implementation("androidx.compose.ui:ui-tooling:$composeUiVersion")
  implementation("androidx.compose.ui:ui-tooling-preview:$composeUiVersion")
  implementation("androidx.compose.material:material-icons-extended:$composeMaterialVersion")

  // Navigation
  implementation("androidx.navigation:navigation-compose:$navigationComposeVersion")

  // Room with KAPT
  implementation("androidx.room:room-runtime:$roomVersion")
  implementation("androidx.room:room-ktx:$roomVersion")
  implementation("androidx.room:room-paging:$roomVersion")
  kapt("androidx.room:room-compiler:$roomVersion")

  // Ktor
  implementation("io.ktor:ktor-client-core:$ktorVersion")
  implementation("io.ktor:ktor-client-okhttp:$ktorVersion")
  implementation("io.ktor:ktor-client-logging:$ktorVersion")
  implementation("io.ktor:ktor-serialization-kotlinx:$ktorVersion")
  implementation("io.ktor:ktor-client-content-negotiation:$ktorVersion")

  // Serialization
  implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:$kotlinxSerializationVersion")
  implementation("org.jetbrains.kotlinx:kotlinx-serialization-core:$kotlinxSerializationVersion")

  // Datetime
  implementation("org.jetbrains.kotlinx:kotlinx-datetime:$kotlinxDatetimeVersion")

  // Coroutines
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$kotlinxCoroutinesVersion")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:$kotlinxCoroutinesVersion")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:$kotlinxCoroutinesPlayServicesVersion")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:$kotlinxCoroutinesVersion")

  // WorkManager
  implementation("androidx.work:work-runtime-ktx:$workManagerVersion")

  // ML Kit Text Recognition
  implementation("com.google.mlkit:text-recognition:$mlkitTextRecognitionVersion")

  // CameraX
  implementation("androidx.camera:camera-core:$cameraXVersion")
  implementation("androidx.camera:camera-camera2:$cameraXVersion")
  implementation("androidx.camera:camera-lifecycle:$cameraXVersion")
  implementation("androidx.camera:camera-view:$cameraXVersion")

  // Coil
  implementation("io.coil-kt:coil-compose:$coilVersion")

  // Biometric
  implementation("androidx.biometric:biometric:$biometricVersion")

  // Security (EncryptedSharedPreferences)
  implementation("androidx.security:security-crypto:$securityCryptoVersion")

  // DataStore
  implementation("androidx.datastore:datastore-preferences:$datastoreVersion")
  implementation("androidx.datastore:datastore-preferences-rxjava3:$datastoreVersion")

  // Browser for CustomTabs (OAuth)
  implementation("androidx.browser:browser:$browserVersion")

  // Testing
  testImplementation("junit:junit:4.13.2")
  testImplementation("org.junit.jupiter:junit-jupiter:5.10.0")
  testImplementation("org.robolectric:robolectric:4.11")
  testImplementation("com.google.truth:truth:1.1.3")
  testImplementation("app.cash.turbine:turbine:1.0.0")
  testImplementation("io.mockk:mockk:1.13.12")
  testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")

  androidTestImplementation("androidx.test:core:1.5.3")
  androidTestImplementation("androidx.test:rules:1.5.3")
  androidTestImplementation("androidx.test.ext:junit:1.5.3")
  androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
  androidTestImplementation("androidx.compose.ui:ui-test-junit4:1.4.3")
  androidTestImplementation("androidx.compose.ui:ui-test-manifest:1.4.3")
  androidTestImplementation("io.mockk:mockk-android:1.13.12")
  debugImplementation("androidx.compose.ui:ui-tooling:1.4.3")
  debugImplementation("androidx.compose.ui:ui-tooling-preview:1.4.3")
}