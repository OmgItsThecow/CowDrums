plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val appVersionName: String = (findProperty("appVersionName") as? String)?.takeIf { it.isNotBlank() } ?: "1.1.0"
val appVersionCode: Int = (findProperty("appVersionCode") as? String)?.toIntOrNull() ?: 10100

android {
    namespace = "com.cowdrums"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.cowdrums"
        minSdk = 26
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        getByName("debug") {
            val ks = file("cowdrums-debug.keystore")
            if (ks.exists()) {
                storeFile = ks
                storePassword = System.getenv("COWDRUMS_KEYSTORE_PASSWORD") ?: "android"
                keyAlias = System.getenv("COWDRUMS_KEY_ALIAS") ?: "cowdrums"
                keyPassword = System.getenv("COWDRUMS_KEY_PASSWORD") ?: "android"
            }
        }
        create("release") {
            val envPath = System.getenv("COWDRUMS_KEYSTORE_PATH")
            val envKs = envPath?.takeIf { it.isNotBlank() }?.let { file(it) }
            val fallbackKs = file("cowdrums-debug.keystore")
            val ks = when {
                envKs != null && envKs.exists() -> envKs
                fallbackKs.exists() -> fallbackKs
                else -> null
            }
            if (ks != null) {
                storeFile = ks
                storePassword = System.getenv("COWDRUMS_KEYSTORE_PASSWORD") ?: "android"
                keyAlias = System.getenv("COWDRUMS_KEY_ALIAS") ?: "cowdrums"
                keyPassword = System.getenv("COWDRUMS_KEY_PASSWORD") ?: "android"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.activity:activity-compose:1.9.3")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
