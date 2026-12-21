plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.tvwebshell"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.tvwebshell"
        minSdk = 22
        targetSdk = 34
        versionCode = 1
        versionName = "0.1"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}

dependencies {
    implementation("org.jsoup:jsoup:1.17.2")
}
