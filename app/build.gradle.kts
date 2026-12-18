plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    // Kod paketi (kaynak dosyaların klasörü) aynı kalıyor
    namespace = "com.example.sokakhikayesi"
    compileSdk = 34

    defaultConfig {
        // Eski Utkugames uygulamasıyla çakışmasın diye yeni uygulama kimliği
        applicationId = "com.example.utkugames2"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "2.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
}
