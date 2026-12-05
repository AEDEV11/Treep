import groovy.json.JsonSlurper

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

fun readLiveClientConfig(packageName: String): Map<String, String> {
    val input = providers.fileContents(layout.projectDirectory.file("src/dev/google-services.json")).asText.orNull
        ?: error("Live development requires src/dev/google-services.json for $packageName.")
    val config = JsonSlurper().parseText(input) as Map<*, *>
    val project = config["project_info"] as Map<*, *>
    val projectId = project["project_id"]
    require(projectId == "treep-c0e36") { "Live development requires Firebase project treep-c0e36." }
    val clients = (config["client"] as List<*>).filterIsInstance<Map<*, *>>()
    val client = clients.singleOrNull {
        val info = it["client_info"] as? Map<*, *>
        val android = info?.get("android_client_info") as? Map<*, *>
        android?.get("package_name") == packageName
    } ?: error("No unique Firebase client registration for $packageName.")
    val info = client["client_info"] as Map<*, *>
    fun required(value: Any?, name: String): String =
        (value as? String)?.takeIf { it.isNotBlank() } ?: error("Missing Firebase $name for $packageName.")
    val apiKey = (client["api_key"] as? List<*>)?.filterIsInstance<Map<*, *>>()?.firstOrNull()?.get("current_key")
    val webClient = (client["oauth_client"] as? List<*>)?.filterIsInstance<Map<*, *>>()
        ?.firstOrNull { (it["client_type"] as? Number)?.toInt() == 3 }?.get("client_id")
    return mapOf(
        "projectId" to projectId.toString(),
        "apiKey" to required(apiKey, "API key"),
        "appId" to required(info["mobilesdk_app_id"], "app ID"),
        "bucket" to required(project["storage_bucket"], "Storage bucket"),
        "webClientId" to required(webClient, "OAuth web client ID"),
    )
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
        targetSdk = libs.versions.target.sdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
        buildConfigField("boolean", "FIREBASE_DEBUG_APP_CHECK", "false")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    flavorDimensions += "environment"
    productFlavors {
        create("dev") {
            dimension = "environment"
            applicationIdSuffix = ".dev"
            buildConfigField("String", "TREEP_ENVIRONMENT", buildConfigString("DEVELOPMENT"))
            val mode = providers.gradleProperty("treepFirebaseDevMode").getOrElse("emulator")
            require(mode in setOf("emulator", "live")) { "treepFirebaseDevMode must be emulator or live." }
            val useEmulators = mode == "emulator"
            val debugAppCheck = providers.gradleProperty("treepFirebaseDevDebugAppCheck").orNull == "true"
            buildConfigField("boolean", "FIREBASE_DEBUG_APP_CHECK", (!useEmulators && debugAppCheck).toString())
            val clientConfig = if (useEmulators) emptyMap() else readLiveClientConfig("com.aedev.treep.partner.dev")
            buildConfigField("String", "FIREBASE_PROJECT_ID", buildConfigString(if (useEmulators) "demo-treep" else clientConfig.getValue("projectId")))
            buildConfigField("String", "FIREBASE_API_KEY", buildConfigString(if (useEmulators) "AIzaSyD00000000000000000000000000000000" else clientConfig.getValue("apiKey")))
            buildConfigField("String", "FIREBASE_APPLICATION_ID", buildConfigString(if (useEmulators) "1:000000000000:android:0000000000000000" else clientConfig.getValue("appId")))
            buildConfigField("String", "FIREBASE_STORAGE_BUCKET", buildConfigString(if (useEmulators) "demo-treep.appspot.com" else clientConfig.getValue("bucket")))
            buildConfigField("String", "FIREBASE_WEB_CLIENT_ID", buildConfigString(clientConfig["webClientId"].orEmpty()))
            buildConfigField("boolean", "FIREBASE_USE_EMULATORS", useEmulators.toString())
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
    ksp(libs.metadata.jvm)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.espresso)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
