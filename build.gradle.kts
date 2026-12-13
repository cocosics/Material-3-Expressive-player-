import java.net.URL

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "app.player"
    compileSdk = 34
    defaultConfig {
        applicationId = "app.player"
        minSdk = 26
        targetSdk = 34
        versionCode = 3
        versionName = "1.2"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.03"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.media3:media3-session:1.4.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("com.google.guava:guava:33.0.0-android")
}

val fontDir = layout.projectDirectory.dir("src/main/assets/fonts").asFile
tasks.register("fetchFonts") {
    doLast {
        try {
            fontDir.mkdirs()
            val base = "https://raw.githubusercontent.com/google/fonts/main/ofl/balsamiqsans/"
            listOf("BalsamiqSans-Regular.ttf", "BalsamiqSans-Bold.ttf").forEach { n ->
                val f = File(fontDir, n)
                if (!f.exists()) {
                    URL(base + n).openStream().use { i -> f.outputStream().use { o -> i.copyTo(o) } }
                }
            }
        } catch (e: Exception) {
            println("Font download skipped: " + e)
        }
    }
}
tasks.matching { it.name == "preBuild" }.configureEach { dependsOn("fetchFonts") }
