plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.animetv"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.animetv"
        minSdk = 21
        targetSdk = 34
        versionCode = 2
        versionName = "1.2.0"
    }

    buildTypes {
        release {
            // The build to install for everyday use: R8-optimized and not debuggable, so it starts faster and
            // uses less memory on the TV than the debug build. Signed with the debug key for sideloading
            // (installs over the debug build; switch to a real key before any store release).
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation("com.bolt:core:1.0.0")
    implementation("androidx.leanback:leanback:1.0.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    // Used directly (lifecycleScope, Dispatchers); declared so it no longer rides in through lifecycle.
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    implementation("org.jsoup:jsoup:1.17.2")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("androidx.webkit:webkit:1.9.0")
    // Local server that hands the shared screens their anime data (same library as CineBolt's backend).
    implementation("org.nanohttpd:nanohttpd:2.3.1")

    testImplementation("junit:junit:4.13.2")
    // Real org.json for JVM unit tests (the android.jar stub throws); same as CineBolt.
    testImplementation("org.json:json:20240303")
}