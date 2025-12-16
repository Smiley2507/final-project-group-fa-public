plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
}

android {
    namespace = "rw.ac.auca.finalprojectgroupfa"
    compileSdk = 34

    defaultConfig {
        applicationId = "rw.ac.auca.finalprojectgroupfa"
        minSdk = 24
        targetSdk = 34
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
}

dependencies {
    implementation(libs.appcompat)
    implementation(platform("androidx.compose:compose-bom:2023.10.01"))
    implementation("androidx.compose.material3:material3")
    implementation("com.google.android.material:material:1.11.0")
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation("androidx.core:core-ktx:1.12.0")
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // Firebase BoM (Bill of Materials)
    implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
    // Add the dependency for the Firebase Crashlytics library
    implementation("com.google.firebase:firebase-crashlytics")

    // You should also have this for analytics, which Crashlytics uses
    implementation("com.google.firebase:firebase-analytics")

    // Firebase dependencies without version (version managed by BoM)
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-database")

    implementation("com.google.firebase:firebase-messaging")

    // Shared Preferences
    implementation("androidx.preference:preference:1.2.1")

    // ViewModel and LiveData (Java version)
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata:2.7.0")

    // Room Database
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")

    // WorkManager for background sync
    implementation("androidx.work:work-runtime:2.9.0")

    // Gson for JSON serialization
    implementation("com.google.code.gson:gson:2.10.1")

    // Retrofit for HTTP requests
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    // Remove duplicate converter-gson line

    // Firebase UI (optional, for easier RecyclerView integration)
    implementation("com.firebaseui:firebase-ui-database:8.0.2")

    // WebRTC for video calls
    implementation("com.mesibo.api:webrtc:1.0.5")
//     implementation("io.github.webrtc-sdk:android:104.5112.02")

    // Socket.IO for signaling (simpler than raw WebSockets)
    implementation("io.socket:socket.io-client:2.1.0")

    // Permissions dispatcher for easy permission handling - USE ANNOTATION PROCESSOR
    implementation("com.github.permissions-dispatcher:permissionsdispatcher:4.9.2")
    annotationProcessor("com.github.permissions-dispatcher:permissionsdispatcher-processor:4.9.2")

    // For image loading in admin panel (optional)
    implementation("com.github.bumptech.glide:glide:4.15.1")
    annotationProcessor("com.github.bumptech.glide:compiler:4.15.1")


}