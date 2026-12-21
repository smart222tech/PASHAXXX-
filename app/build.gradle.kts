plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.tvwebshell"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.tvwebshell"
        minSdk = 22
        targetSdk = 28
        versionCode = 1
        versionName = "0.1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("org.jsoup:jsoup:1.17.2")
}
