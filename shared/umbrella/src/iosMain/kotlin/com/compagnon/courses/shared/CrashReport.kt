package com.compagnon.courses.shared

import kotlin.experimental.ExperimentalNativeApi

/**
 * A Kotlin exception as Crashlytics records it (`ExceptionModel` in Swift): its type, its message and the return
 * addresses of its stack, which Crashlytics symbolicates with the app's dSYM (the Kotlin framework is linked into
 * the app). Causes are appended to the reason.
 */
class CrashReport(val name: String, val reason: String, val stackAddresses: List<Long>)

@OptIn(ExperimentalNativeApi::class)
fun crashReportOf(throwable: Throwable): CrashReport {
    val reason = buildString {
        append(throwable.message ?: "")
        var cause = throwable.cause
        var depth = 0
        while (cause != null && depth < MAX_CAUSES) {
            append(" / caused by ").append(cause::class.qualifiedName ?: "Throwable")
            cause.message?.let { append(": ").append(it) }
            cause = cause.cause
            depth++
        }
    }
    return CrashReport(
        name = throwable::class.qualifiedName ?: "KotlinThrowable",
        reason = reason.take(MAX_REASON),
        stackAddresses = throwable.getStackTraceAddresses(),
    )
}

private const val MAX_CAUSES = 5
private const val MAX_REASON = 1_000
