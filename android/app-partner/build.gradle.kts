import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.google.services)
}

googleServices {
    // Staging and production have no Firebase registration; their app starts unconfigured.
    missingGoogleServicesStrategy = MissingGoogleServicesStrategy.IGNORE
}

android {
    namespace = "com.aedev.treep.partner"
    compileSdk {
        version = release(libs.versions.compile.sdk.get().toInt()) {
            minorApiLevel = libs.versions.compile.minor.sdk.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "com.aedev.treep.partner"
        minSdk = libs.versions.min.sdk.get().toInt()
        //noinspection OldTargetApi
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
            buildConfigField("String", "TREEP_ENVIRONMENT", "\"DEVELOPMENT\"")
        }
        create("staging") {
            dimension = "environment"
            applicationIdSuffix = ".staging"
            buildConfigField("String", "TREEP_ENVIRONMENT", "\"STAGING\"")
            if (!layout.projectDirectory.file("src/staging/google-services.json").asFile.isFile) {
                resValue("string", "default_web_client_id", "")
            }
        }
        create("prod") {
            dimension = "environment"
            buildConfigField("String", "TREEP_ENVIRONMENT", "\"PRODUCTION\"")
            if (!layout.projectDirectory.file("src/prod/google-services.json").asFile.isFile) {
                resValue("string", "default_web_client_id", "")
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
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

val verifyDevGoogleServices = tasks.register("verifyDevGoogleServices") {
    val devConfigFile = project.layout.projectDirectory.file("src/dev/google-services.json").asFile
    doFirst {
        require(devConfigFile.isFile) {
            "Development requires its app-specific src/dev/google-services.json."
        }
    }
}

tasks.configureEach {
    if ((name.startsWith("preDev") && name.endsWith("Build")) ||
        (name.startsWith("processDev") && name.endsWith("GoogleServices"))
    ) {
        dependsOn(verifyDevGoogleServices)
    }
    if (name.startsWith("processStaging") && name.endsWith("GoogleServices")) {
        enabled = project.layout.projectDirectory.file("src/staging/google-services.json").asFile.isFile
    }
    if (name.startsWith("processProd") && name.endsWith("GoogleServices")) {
        enabled = project.layout.projectDirectory.file("src/prod/google-services.json").asFile.isFile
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
    ksp(libs.metadata.jvm)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.espresso)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
