package com.compagnon.courses.android

import android.app.Application
import android.content.res.Configuration
import com.compagnon.courses.android.observability.FirebaseAnalyticsSink
import com.compagnon.courses.android.observability.FirebaseCrashReporter
import com.compagnon.courses.core.data.CatalogScope
import com.compagnon.courses.core.data.CatalogUpdater
import com.compagnon.courses.core.data.TelemetryController
import com.compagnon.courses.core.observability.AnalyticsSink
import com.compagnon.courses.core.observability.CrashReporter
import com.compagnon.courses.core.observability.configureLogging
import com.compagnon.courses.shared.sharedModules
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import java.util.Locale

class CompagnonApplication : Application() {

    private lateinit var catalogUpdater: CatalogUpdater

    override fun onCreate() {
        super.onCreate()
        val crashReporter = crashReporter()
        configureLogging(crashReporter, debug = BuildConfig.DEBUG)
        val koin = startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.INFO else Level.ERROR)
            androidContext(this@CompagnonApplication)
            modules(sharedModules(deviceCatalogScope(), crashReporter, analyticsSink()))
        }.koin
        // The catalog bundled in the app is installed in the background (first launch, app update, other language).
        catalogUpdater = koin.get()
        catalogUpdater.start()
        // Usage statistics follow the stored consent (none before « Accepter »).
        koin.get<TelemetryController>().start()
    }

    // Android keeps the process when the phone language changes: onCreate does not run again.
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        catalogUpdater.switchTo(deviceCatalogScope())
    }

    /**
     * Crashlytics when Firebase is configured (google-services.json at build time, see build.gradle.kts), otherwise
     * no reports. Firebase initialises itself before onCreate.
     */
    private fun crashReporter(): CrashReporter = if (FirebaseApp.getApps(this).isEmpty()) {
        CrashReporter.NoOp
    } else {
        FirebaseCrashReporter(FirebaseCrashlytics.getInstance())
    }

    /**
     * Firebase Analytics in release builds when Firebase is configured; null otherwise (no consent is asked). Debug
     * builds send nothing, like Crashlytics.
     */
    private fun analyticsSink(): AnalyticsSink? = if (BuildConfig.DEBUG || FirebaseApp.getApps(this).isEmpty()) {
        null
    } else {
        FirebaseAnalyticsSink(FirebaseAnalytics.getInstance(this))
    }

    /** French devices get the regional French catalog, every other language the English one. */
    private fun deviceCatalogScope() = CatalogScope.forDevice(Locale.getDefault().toLanguageTag())
}
