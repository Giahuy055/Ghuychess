plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {\n compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }\n kotlinOptions { jvmTarget = "17" }
    namespace = "com.ghuychess.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.ghuychess.app"
        minSdk = 23
        targetSdk = 35
        versionCode = 7
        versionName = "1.6-sakura"
    }
}
