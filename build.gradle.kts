plugins {
    id("com.android.application") version "8.3.0" apply false
    kotlin("android") version "1.9.0" apply false
}

buildscript {
    dependencies {
        classpath("com.google.gms:google-services:4.4.0")
    }
}

// ❌ Elimina todo `repositories` de aquí
// Gradle ahora usará los repos definidos en settings.gradle.kts
