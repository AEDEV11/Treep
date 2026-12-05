plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.google.services) apply false
}

val compileFirebaseFunctions = tasks.register<Exec>("compileFirebaseFunctions") {
    group = "verification"
    description = "Compiles local Firebase Functions with the repository-pinned dependencies."
    workingDir(rootDir)
    commandLine("npm", "run", "test:functions:unit")
}

val firebaseVehicleTests = tasks.register<Exec>("testFirebaseOperations") {
    group = "verification"
    description = "Runs the local demo-treep vehicle, driver and assignment integration suite."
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

tasks.register<Exec>("testFirebaseRoutes") {
    group = "verification"
    description = "Runs the local demo-treep route integration suite."
    dependsOn(compileFirebaseFunctions)
    mustRunAfter(firebaseVehicleTests)
    workingDir(rootDir)
    environment.remove("FIREBASE_TOKEN")
    environment.remove("GOOGLE_APPLICATION_CREDENTIALS")
    environment("FUNCTIONS_DISCOVERY_TIMEOUT", "60")
    val report = layout.buildDirectory.file("reports/firebase/routes.xml")
    doFirst {
        val reportFile = report.get().asFile
        reportFile.parentFile.mkdirs()
        reportFile.delete()
    }
    commandLine(
        "./node_modules/.bin/firebase", "emulators:exec",
        "--project", "demo-treep", "--only", "auth,firestore,functions",
        "node --test --test-timeout=200000 --test-reporter=spec --test-reporter-destination=stdout " +
            "--test-reporter=junit --test-reporter-destination=build/reports/firebase/routes.xml " +
            "tests/firebase/phase3.routes.test.mjs",
    )
}

tasks.register<Exec>("testFirebaseTrips") {
    group = "verification"
    description = "Runs the local demo-treep trip integration suite."
    dependsOn(compileFirebaseFunctions)
    mustRunAfter(firebaseVehicleTests, "testFirebaseRoutes")
    workingDir(rootDir)
    environment.remove("FIREBASE_TOKEN")
    environment.remove("GOOGLE_APPLICATION_CREDENTIALS")
    environment("FUNCTIONS_DISCOVERY_TIMEOUT", "60")
    val report = layout.buildDirectory.file("reports/firebase/trips.xml")
    doFirst {
        val reportFile = report.get().asFile
        reportFile.parentFile.mkdirs()
        reportFile.delete()
    }
    commandLine(
        "./node_modules/.bin/firebase", "emulators:exec",
        "--project", "demo-treep", "--only", "auth,firestore,functions",
        "node --test --test-timeout=200000 --test-reporter=spec --test-reporter-destination=stdout " +
            "--test-reporter=junit --test-reporter-destination=build/reports/firebase/trips.xml " +
            "tests/firebase/phase3.trips.test.mjs",
    )
}

tasks.register<Exec>("testFirebaseManualBookings") {
    group = "verification"
    description = "Runs the local demo-treep manual booking and capacity integration suite."
    dependsOn(compileFirebaseFunctions)
    mustRunAfter(firebaseVehicleTests, "testFirebaseRoutes", "testFirebaseTrips")
    workingDir(rootDir)
    environment.remove("FIREBASE_TOKEN")
    environment.remove("GOOGLE_APPLICATION_CREDENTIALS")
    environment("FUNCTIONS_DISCOVERY_TIMEOUT", "60")
    val report = layout.buildDirectory.file("reports/firebase/manual-bookings.xml")
    doFirst {
        val reportFile = report.get().asFile
        reportFile.parentFile.mkdirs()
        reportFile.delete()
    }
    commandLine(
        "./node_modules/.bin/firebase", "emulators:exec",
        "--project", "demo-treep", "--only", "auth,firestore,functions",
        "node --test --test-timeout=200000 --test-reporter=spec --test-reporter-destination=stdout " +
            "--test-reporter=junit --test-reporter-destination=build/reports/firebase/manual-bookings.xml " +
            "tests/firebase/phase3.manual-bookings.test.mjs",
    )
}

tasks.register<Exec>("testFirebaseManifests") {
    group = "verification"
    description = "Runs the local demo-treep trip manifest integration suite."
    dependsOn(compileFirebaseFunctions)
    mustRunAfter(firebaseVehicleTests, "testFirebaseRoutes", "testFirebaseTrips", "testFirebaseManualBookings")
    workingDir(rootDir)
    environment.remove("FIREBASE_TOKEN")
    environment.remove("GOOGLE_APPLICATION_CREDENTIALS")
    environment("FUNCTIONS_DISCOVERY_TIMEOUT", "60")
    val report = layout.buildDirectory.file("reports/firebase/manifests.xml")
    doFirst {
        val reportFile = report.get().asFile
        reportFile.parentFile.mkdirs()
        reportFile.delete()
    }
    commandLine(
        "./node_modules/.bin/firebase", "emulators:exec",
        "--project", "demo-treep", "--only", "auth,firestore,functions",
        "node --test --test-timeout=200000 --test-reporter=spec --test-reporter-destination=stdout " +
            "--test-reporter=junit --test-reporter-destination=build/reports/firebase/manifests.xml " +
            "tests/firebase/phase3.manifests.test.mjs",
    )
}

tasks.register<Exec>("testFirebasePartnerDashboard") {
    group = "verification"
    description = "Runs the local demo-treep Partner dashboard integration suite."
    dependsOn(compileFirebaseFunctions)
    mustRunAfter(firebaseVehicleTests, "testFirebaseRoutes", "testFirebaseTrips", "testFirebaseManualBookings", "testFirebaseManifests")
    workingDir(rootDir)
    environment.remove("FIREBASE_TOKEN")
    environment.remove("GOOGLE_APPLICATION_CREDENTIALS")
    environment("FUNCTIONS_DISCOVERY_TIMEOUT", "60")
    val report = layout.buildDirectory.file("reports/firebase/partner-dashboard.xml")
    doFirst {
        val reportFile = report.get().asFile
        reportFile.parentFile.mkdirs()
        reportFile.delete()
    }
    commandLine(
        "./node_modules/.bin/firebase", "emulators:exec",
        "--project", "demo-treep", "--only", "auth,firestore,functions",
        "node --test --test-timeout=200000 --test-reporter=spec --test-reporter-destination=stdout " +
            "--test-reporter=junit --test-reporter-destination=build/reports/firebase/partner-dashboard.xml " +
            "tests/firebase/phase3.partner-dashboard.test.mjs",
    )
}

tasks.register<Exec>("testFirebaseAdminOperations") {
    group = "verification"
    description = "Runs the local demo-treep Super Admin operations integration suite."
    dependsOn(compileFirebaseFunctions)
    mustRunAfter(firebaseVehicleTests, "testFirebaseRoutes", "testFirebaseTrips", "testFirebaseManualBookings", "testFirebaseManifests", "testFirebasePartnerDashboard")
    workingDir(rootDir)
    environment.remove("FIREBASE_TOKEN")
    environment.remove("GOOGLE_APPLICATION_CREDENTIALS")
    environment("FUNCTIONS_DISCOVERY_TIMEOUT", "60")
    val report = layout.buildDirectory.file("reports/firebase/admin-operations.xml")
    doFirst {
        val reportFile = report.get().asFile
        reportFile.parentFile.mkdirs()
        reportFile.delete()
    }
    commandLine(
        "./node_modules/.bin/firebase", "emulators:exec",
        "--project", "demo-treep", "--only", "auth,firestore,functions",
        "node --test --test-timeout=200000 --test-reporter=spec --test-reporter-destination=stdout " +
            "--test-reporter=junit --test-reporter-destination=build/reports/firebase/admin-operations.xml " +
            "tests/firebase/phase3.admin-operations.test.mjs",
    )
}

tasks.register<Exec>("testFirebaseAdminBrowser") {
    group = "verification"
    description = "Runs the compiled Admin browser suite against demo-treep."
    dependsOn(compileFirebaseFunctions)
    mustRunAfter("testFirebaseAdminOperations", "testFirebaseRegressions")
    workingDir(rootDir)
    environment.remove("FIREBASE_TOKEN")
    environment.remove("GOOGLE_APPLICATION_CREDENTIALS")
    environment("FUNCTIONS_DISCOVERY_TIMEOUT", "60")
    commandLine("npm", "run", "test:admin:ui:compiled")
}

tasks.register<Exec>("testFirebaseRegressions") {
    group = "verification"
    description = "Runs existing demo-treep identity and Firebase Rules regression tests."
    dependsOn(compileFirebaseFunctions)
    workingDir(rootDir)
    environment.remove("FIREBASE_TOKEN")
    environment.remove("GOOGLE_APPLICATION_CREDENTIALS")
    commandLine("npm", "run", "test:emulators")
    mustRunAfter(
        firebaseVehicleTests,
        "testFirebaseRoutes",
        "testFirebaseTrips",
        "testFirebaseManualBookings",
        "testFirebaseManifests",
        "testFirebasePartnerDashboard",
        "testFirebaseAdminOperations",
    )
}
