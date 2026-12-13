plugins {
    id("com.android.application")
}

android {
    namespace = "com.iaemtary.wamoledblack"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.iaemtary.wamoledblack"
        minSdk = 28
        targetSdk = 34
        versionCode = 3
        versionName = "1.3"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    compileOnly("de.robv.android.xposed:api:82")
}
