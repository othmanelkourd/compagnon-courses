package com.compagnon.courses.shared

import com.compagnon.courses.core.data.CatalogScope
import com.compagnon.courses.core.data.CatalogUpdater
import com.compagnon.courses.core.data.TelemetryController
import com.compagnon.courses.core.observability.AnalyticsSink
import com.compagnon.courses.core.observability.CrashReporter
import com.compagnon.courses.core.observability.configureLogging
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.mp.KoinPlatform
import kotlin.experimental.ExperimentalNativeApi

/**
 * Starts Koin for the iOS app, with the catalog locale chosen from the device language (`Locale.current.identifier`:
 * `fr_FR`, `en_GB`…): French gets the French catalog, any other language English. The catalog country stays `FR`
 * until other markets launch. Call it once, from the `App` initializer, before creating any ViewModel. Calling it
 * again is a no-op (the first configuration wins).
 *
 * Starts the [CatalogUpdater] (the catalog bundled in the app is installed in the background) and the
 * [TelemetryController] (usage statistics follow the stored consent).
 *
 * @param crashReporter Crashlytics (`FirebaseCrashReporter` in Swift), or `CrashReporterNoOp` without Firebase: it
 *   receives the logs (breadcrumbs), the logged errors and the Kotlin exceptions that crash the app.
 * @param analyticsSink Firebase Analytics, or nil without Firebase and in Debug builds (no consent is asked).
 */
fun doInitKoin(deviceLanguage: String, crashReporter: CrashReporter, analyticsSink: AnalyticsSink?) {
    if (KoinPlatform.getKoinOrNull() != null) return
    configureLogging(crashReporter, debug = isDebugBinary())
    if (crashReporter != CrashReporter.NoOp) reportUncaughtExceptions(crashReporter)
    val koin = startSharedKoin(
        scope = CatalogScope.forDevice(deviceLanguage),
        crashReporter = crashReporter,
        analyticsSink = analyticsSink,
    )
    koin.get<CatalogUpdater>().start()
    koin.get<TelemetryController>().start()
}

/** Starts the global Koin application unless one is already running; [overrides] replace shared definitions (tests). */
internal fun startSharedKoin(
    overrides: List<Module> = emptyList(),
    scope: CatalogScope = CatalogScope.DEFAULT,
    crashReporter: CrashReporter = CrashReporter.NoOp,
    analyticsSink: AnalyticsSink? = null,
): Koin = KoinPlatform.getKoinOrNull()
    ?: startKoin { modules(sharedModules(scope, crashReporter, analyticsSink) + overrides) }.koin

@OptIn(ExperimentalNativeApi::class)
private fun isDebugBinary(): Boolean = Platform.isDebugBinary

/**
 * A Kotlin exception nobody caught ends the app: it is recorded first with its Kotlin stack (symbolicated by
 * Crashlytics with the app's dSYM), then the app crashes as before (Crashlytics records the crash too).
 */
@OptIn(ExperimentalNativeApi::class)
private fun reportUncaughtExceptions(crashReporter: CrashReporter) {
    val previous = setUnhandledExceptionHook { throwable ->
        crashReporter.log("F/Uncaught: the app stops on a Kotlin exception")
        crashReporter.recordNonFatal(throwable)
    }
    check(previous == null) { "An unhandled exception hook was already set" }
}
