plugins {
    alias(libs.plugins.compagnon.kmp.library)
}

// Observability seen from the shared code: interfaces only. The apps implement them with Firebase (androidApp,
// iosApp) and pass them in at launch; without Firebase configuration they keep the no-op implementations.
kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.kermit)
        }
    }
}
