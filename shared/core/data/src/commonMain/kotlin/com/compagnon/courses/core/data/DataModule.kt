package com.compagnon.courses.core.data

import app.cash.sqldelight.db.SqlDriver
import co.touchlab.kermit.Logger
import com.compagnon.courses.core.database.CompagnonDatabase
import com.compagnon.courses.core.database.createDatabase
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.dsl.module
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC
import kotlin.time.Clock

/**
 * Koin definitions of the local data: [CatalogScope], [Clock], [IdGenerator], [CompagnonDatabase], the
 * repositories (privacy settings included), the [CatalogUpdater] and the [TelemetryController] (both started by the
 * apps at launch). Requires a [SqlDriver] (one per platform) and the app's `Analytics` (see `:shared:umbrella`).
 * The catalog comes from the app itself (ADR-012).
 */
@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
fun dataModule(scope: CatalogScope = CatalogScope.DEFAULT): Module = module {
    single<Clock> { Clock.System }
    single<IdGenerator> { UuidV7Generator }
    single { createDatabase(get<SqlDriver>()) }
    single { CatalogRepository(database = get(), clock = get()) }
    single {
        CatalogUpdater(catalog = get(), scope = scope, appScope = appScope())
    }
    factory { get<CatalogUpdater>().currentScope }
    single { HouseholdRepository(database = get(), country = get<CatalogScope>().country, clock = get()) }
    single { ShoppingListRepository(database = get(), ids = get(), clock = get()) }
    single { QuestionRepository(database = get(), households = get(), ids = get(), clock = get()) }
    single { PrivacySettingsRepository(database = get(), clock = get()) }
    single { TelemetryController(privacy = get(), analytics = get(), appScope = appScope()) }
}

/**
 * The scope of the app-wide jobs, which outlive the screens. A failed job is logged as an error (a non-fatal crash
 * report in release builds) instead of crashing the app; the other jobs go on.
 */
private fun appScope(): CoroutineScope = CoroutineScope(
    SupervisorJob() + Dispatchers.Default + CoroutineExceptionHandler { _, error ->
        Logger.withTag("AppScope").e(error) { "A background job of the app failed" }
    },
)
