plugins {
    id("com.android.application")
    kotlin("android")
}

android {
    namespace = "com.example.greenroots"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.greenroots"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("androidx.activity:activity-ktx:1.7.2")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.cardview:cardview:1.0.0")

    // Glide (solo una versión, con soporte para Java)
    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    // Glide para Java
    implementation ("com.github.bumptech.glide:glide:4.16.0")

    // Firebase
    implementation(platform("com.google.firebase:firebase-bom:32.2.2"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-storage-ktx")
    implementation("androidx.recyclerview:recyclerview:1.3.1")


    // Mapas libres sin API Key
    implementation("org.osmdroid:osmdroid-android:6.1.13")

    // Para obtener la ubicación en tiempo real
    implementation("com.google.android.gms:play-services-location:21.0.1")
    // Google Maps
    implementation("com.google.android.gms:play-services-maps:18.1.0")

    // Mapas libres sin API Key
    implementation("org.osmdroid:osmdroid-android:6.1.13")

// Para obtener la ubicación en tiempo real si quieres
    implementation("com.google.android.gms:play-services-location:21.0.1")






}

apply(plugin = "com.google.gms.google-services")
