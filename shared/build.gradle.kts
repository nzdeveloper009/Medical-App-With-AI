plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    id("kotlin-parcelize")
}

android {
    namespace = "com.android.shared"

    compileSdk {
        version = release(36)
    }

    defaultConfig {
        minSdk = 28

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_21.toString()
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    api(libs.androidx.core.ktx)
    api(libs.androidx.appcompat)
    api(libs.material)
    api(libs.androidx.constraintlayout)

    // lifecycle
    api(libs.androidx.lifecycle.viewmodel.ktx)
    api(libs.androidx.lifecycle.livedata.ktx)
    api(libs.androidx.lifecycle.runtime.ktx)


    // coroutines
//    api("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
//    api("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

    // firebase
    api(platform(libs.firebase.bom))
    api(libs.firebase.auth)
    api(libs.firebase.database)
    api(libs.firebase.storage)


    // koin - di
    api(platform(libs.koin.bom))
    api(libs.koin.core)
    api(libs.koin.android)
    api(libs.koin.coroutine)
    api(libs.koin.androidx.workmanager)
    api(libs.koin.androidx.navigation)
    api(libs.koin.androidx.startup)

    // startup - initializer
    api(libs.androidx.startup.runtime)


    // TensorFlow Lite
    api(libs.tf.lite)
    api(libs.tf.lite.support)
    api(libs.tf.lite.metadata)
    // Add these for better compatibility:
    api(libs.tensorflow.lite.gpu)
    api(libs.tensorflow.lite.select.tf.ops)  // ← IMPORTANT
}