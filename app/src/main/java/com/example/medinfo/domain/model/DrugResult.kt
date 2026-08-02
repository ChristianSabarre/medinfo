package com.example.medinfo.domain.model

/**
 * Result of a repository call.
 *
 * Deliberately not [kotlin.Result]: that can only carry a [Throwable], which is what pushed the
 * old ViewModel into matching on `exception.message?.contains("Network")`. A sealed error type
 * lets the UI branch on the actual failure and keeps user-facing copy in `strings.xml`.
 */
sealed interface DrugResult<out T> {
    data class Success<T>(val data: T) : DrugResult<T>
    data class Failure(val error: DrugError) : DrugResult<Nothing>
}

sealed interface DrugError {
    /** No usable connection, DNS failure, timeout. */
    data object Network : DrugError

    /** openFDA returns 404 when a search matches no reports at all. */
    data object NotFound : DrugError

    /** openFDA rate limit (429). 240 requests/min without an API key. */
    data object RateLimited : DrugError

    data class Server(val code: Int) : DrugError

    data class Unexpected(val cause: String?) : DrugError
}
