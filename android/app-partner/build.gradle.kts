plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
}

fun buildConfigString(value: String): String =
    "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\""

fun firebaseProperty(name: String): String =
    providers.gradleProperty(name).orNull.orEmpty()

android {
    namespace = "com.aedev.treep.partner"
    compileSdk = libs.versions.compile.sdk.get().toInt()

    defaultConfig {
        applicationId = "com.aedev.treep.partner"
        minSdk = libs.versions.min.sdk.get().toInt()
        targetSdk = libs.versions.target.sdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    flavorDimensions += "environment"
    productFlavors {
        create("dev") {
            dimension = "environment"
            applicationIdSuffix = ".dev"
            buildConfigField("String", "TREEP_ENVIRONMENT", buildConfigString("DEVELOPMENT"))
            buildConfigField("String", "FIREBASE_PROJECT_ID", buildConfigString("demo-treep"))
            buildConfigField("String", "FIREBASE_API_KEY", buildConfigString("demo-api-key"))
            buildConfigField(
                "String",
                "FIREBASE_APPLICATION_ID",
                buildConfigString("1:000000000000:android:0000000000000000"),
            )
            buildConfigField(
                "String",
                "FIREBASE_STORAGE_BUCKET",
                buildConfigString("demo-treep.appspot.com"),
            )
            buildConfigField(
                "String",
                "FIREBASE_WEB_CLIENT_ID",
                buildConfigString(firebaseProperty("treepFirebaseDevelopmentWebClientId")),
            )
            buildConfigField("boolean", "FIREBASE_USE_EMULATORS", "true")
            buildConfigField(
                "String",
                "FIREBASE_EMULATOR_HOST",
                buildConfigString(firebaseProperty("treepFirebaseEmulatorHost").ifBlank { "10.0.2.2" }),
            )
        }
        create("staging") {
            dimension = "environment"
            applicationIdSuffix = ".staging"
            buildConfigField("String", "TREEP_ENVIRONMENT", buildConfigString("STAGING"))
            buildConfigField(
                "String",
                "FIREBASE_PROJECT_ID",
                buildConfigString(firebaseProperty("treepFirebaseStagingProjectId")),
            )
            buildConfigField(
                "String",
                "FIREBASE_API_KEY",
                buildConfigString(firebaseProperty("treepFirebaseStagingApiKey")),
            )
            buildConfigField(
                "String",
                "FIREBASE_APPLICATION_ID",
                buildConfigString(firebaseProperty("treepFirebaseStagingApplicationId")),
            )
            buildConfigField(
                "String",
                "FIREBASE_STORAGE_BUCKET",
                buildConfigString(firebaseProperty("treepFirebaseStagingStorageBucket")),
            )
            buildConfigField(
                "String",
                "FIREBASE_WEB_CLIENT_ID",
                buildConfigString(firebaseProperty("treepFirebaseStagingWebClientId")),
            )
            buildConfigField("boolean", "FIREBASE_USE_EMULATORS", "false")
            buildConfigField("String", "FIREBASE_EMULATOR_HOST", buildConfigString(""))
        }
        create("prod") {
            dimension = "environment"
            buildConfigField("String", "TREEP_ENVIRONMENT", buildConfigString("PRODUCTION"))
            buildConfigField(
                "String",
                "FIREBASE_PROJECT_ID",
                buildConfigString(""),
            )
            buildConfigField(
                "String",
                "FIREBASE_API_KEY",
                buildConfigString(""),
            )
            buildConfigField(
                "String",
                "FIREBASE_APPLICATION_ID",
                buildConfigString(""),
            )
            buildConfigField(
                "String",
                "FIREBASE_STORAGE_BUCKET",
                buildConfigString(""),
            )
            buildConfigField("String", "FIREBASE_WEB_CLIENT_ID", buildConfigString(""))
            buildConfigField("boolean", "FIREBASE_USE_EMULATORS", "false")
            buildConfigField("String", "FIREBASE_EMULATOR_HOST", buildConfigString(""))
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
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:navigation"))
    implementation(project(":core:firebase"))
    implementation(project(":core:identity"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
