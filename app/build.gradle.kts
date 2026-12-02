plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.pathfinder"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 26
        targetSdk = 37
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")
}
