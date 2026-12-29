import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.secrets.gradle.plugin)
    alias(libs.plugins.ben.manes.versions)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.androidx.baselineprofile)
}

secrets {
    defaultPropertiesFileName = "secrets.defaults.properties"
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
        freeCompilerArgs.addAll(
            "-XXLanguage:+PropertyParamAnnotationDefaultTargetMode",
            "-opt-in=androidx.compose.animation.ExperimentalAnimationApi",
        )
    }
}

android {
    namespace = "bose.ankush.weatherify"
    compileSdk {
        version =
            release(
                libs.versions.compileSdk
                    .get()
                    .toInt(),
            ) {
                minorApiLevel =
                    libs.versions.compileSdkMinor
                        .get()
                        .toInt()
            }
    }

    defaultConfig {
        applicationId = "bose.ankush.weatherify"
        minSdk =
            libs.versions.minSdk
                .get()
                .toInt()
        targetSdk =
            libs.versions.targetSdk
                .get()
                .toInt()
        versionCode = ConfigData.versionCode
        versionName = ConfigData.versionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    @Suppress("UnstableApiUsage")
    androidResources {
        localeFilters += listOf("en", "hi", "iw", "bn", "kn", "ml", "ta", "te")
    }

    packaging {
        resources {
            excludes += "META-INF/versions/9/previous-compilation-data.bin"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.getByName("debug")
            // Release signing config should be configured via gradle.properties or build command
            // e.g., -Pandroid.injected.signing.store.file=/path/to/release.keystore
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = false
    }
}

dependencies {

    api(project(":common-ui"))
    api(project(":feature:auth"))
    api(project(":feature:language"))
    api(project(":feature:payment"))
    api(project(":feature:finder"))
    api(project(":feature:home"))
    api(project(":feature:settings"))
    api(project(":navigation"))
    api(project(":routing"))
    api(project(":storage"))
    api(project(":network"))
    api(project(":analytics"))

    // Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.google.material)
    implementation(libs.androidx.navigation3.runtime)

    implementation(libs.google.play.app.update)
    implementation(libs.google.play.app.update.ktx)
    implementation(libs.androidx.core.splashscreen)

    // Installs the generated baseline profile on sideloaded/non-Play installs too.
    implementation(libs.androidx.profileinstaller)
    baselineProfile(project(":baselineprofile"))

    // Wearable Data Layer API — phone<->watch messaging/data sync.
    implementation(libs.google.play.services.wearable)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation("androidx.compose.runtime:runtime-saveable")
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    // Unit Testing
    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.mockk)

    // Networking
    implementation(libs.gson)

    // Firebase - BOM
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.perf)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.crashlytics)

    // Coroutines
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    // Date/Time (KMP-compatible, replaces java.time)
    implementation(libs.kotlinx.datetime)

    // Miscellaneous
    implementation(libs.timber)

    // Memory leak
    debugImplementation(libs.leakcanary.android)

    // Payment SDK (Android-only — Razorpay checkout is launched from the app layer)
    implementation(libs.razorpay.checkout)

    // Koin — app and feature DI graph
    implementation(libs.koin.android)
    // Koin Compose Multiplatform — needed to host KoinContext for feature modules
    // (e.g. :feature:finder) that resolve ViewModels via koinViewModel() in commonMain.
    implementation(libs.koin.compose)
}

// com.razorpay:checkout:1.6.41 pulls in standard-core via a dynamic "latest.integration" version,
// which resolves to releases that split out com.razorpay:core as a separate artifact while keeping
// the same com.razorpay namespace on both — AGP rejects that as a duplicate namespace. Pin to the
// last version before the split.
configurations.all {
    resolutionStrategy {
        force(libs.razorpay.standard.core)
    }
}
