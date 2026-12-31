import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// সাইনিং কী রিপোতে রাখা হয় না। keystore.properties না থাকলে release বিল্ড সাইন হবে না।
val keys = Properties().apply {
    rootProject.file("keystore.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}

android {
    namespace = "info.mirzaalamin.chandra"
    compileSdk = 36
    defaultConfig {
        applicationId = "info.mirzaalamin.chandra"
        minSdk = 24
        targetSdk = 36
        versionCode = 10
        versionName = "2.4"
        // নেট ছাড়া খোঁজার তালিকা নামানোর কোড; রিপোতে থাকে না
        buildConfigField("String", "OFFLINE_SECRET", "\"${keys.getProperty("offlineSecret", "")}\"")
    }
    signingConfigs {
        if (keys.isNotEmpty()) create("release") {
            storeFile = file(keys.getProperty("storeFile"))
            storePassword = keys.getProperty("storePassword")
            keyAlias = keys.getProperty("keyAlias")
            keyPassword = keys.getProperty("keyPassword")
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true; buildConfig = true }
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.core:core-ktx:1.17.0")
    // কাচের মতো ঝাপসা মেনু (Android 12+; পুরনো ফোনে শুধু আধা-স্বচ্ছ রং)
    implementation("dev.chrisbanes.haze:haze:1.7.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
