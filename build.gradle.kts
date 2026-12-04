plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt.android) apply false
}

val compileFirebaseFunctions = tasks.register<Exec>("compileFirebaseFunctions") {
    group = "verification"
    description = "Compiles local Firebase Functions with the repository-pinned dependencies."
    workingDir(rootDir)
    commandLine("npm", "run", "test:functions:unit")
}

tasks.register<Exec>("testFirebaseOperations") {
    group = "verification"
    description = "Runs the local demo-treep Firebase operations integration suite."
    dependsOn(compileFirebaseFunctions)
    workingDir(rootDir)
    environment.remove("FIREBASE_TOKEN")
    environment.remove("GOOGLE_APPLICATION_CREDENTIALS")
    environment("FUNCTIONS_DISCOVERY_TIMEOUT", "60")
    commandLine(
        "./node_modules/.bin/firebase", "emulators:exec",
        "--project", "demo-treep", "--only", "auth,firestore,functions",
        "node --test tests/firebase/phase3.vehicles.test.mjs",
    )
}

tasks.register<Exec>("testFirebaseRegressions") {
    group = "verification"
    description = "Runs existing demo-treep identity and Firebase Rules regression tests."
    dependsOn(compileFirebaseFunctions)
    workingDir(rootDir)
    environment.remove("FIREBASE_TOKEN")
    environment.remove("GOOGLE_APPLICATION_CREDENTIALS")
    commandLine("npm", "run", "test:emulators")
    mustRunAfter("testFirebaseOperations")
}
