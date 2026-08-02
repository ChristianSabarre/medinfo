package com.example.medinfo.data.repository

import com.example.medinfo.data.mapper.DrugCardMapper
import com.example.medinfo.data.remote.OpenFdaApiService
import com.example.medinfo.domain.model.DrugCard
import com.example.medinfo.domain.model.DrugError
import com.example.medinfo.domain.model.DrugResult
import com.example.medinfo.domain.repository.DrugRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpenFdaDrugRepository @Inject constructor(
    private val apiService: OpenFdaApiService,
    private val ioDispatcher: CoroutineDispatcher,
) : DrugRepository {

    /** Results of the most recent successful search, keyed by [DrugCard.id]. */
    @Volatile
    private var cache: Map<String, DrugCard> = emptyMap()

    @Volatile
    private var disclaimer: String? = null

    override suspend fun searchByMedicineName(
        medicineName: String,
    ): DrugResult<List<DrugCard>> = withContext(ioDispatcher) {
        try {
            val query = "patient.drug.medicinalproduct:\"$medicineName\""
            val response = apiService.searchDrugEvents(query)

            if (!response.isSuccessful) {
                return@withContext DrugResult.Failure(response.code().toDrugError())
            }

            val body = response.body()
            disclaimer = body?.meta?.disclaimer

            val cards = DrugCardMapper.mapEvents(body?.results.orEmpty(), medicineName)
            cache = cards.associateBy { it.id }
            DrugResult.Success(cards)
        } catch (e: IOException) {
            // No connection, DNS failure, socket timeout.
            DrugResult.Failure(DrugError.Network)
        } catch (e: Exception) {
            DrugResult.Failure(DrugError.Unexpected(e.message))
        }
    }

    override fun cachedDrug(id: String): DrugCard? = cache[id]

    override fun lastDisclaimer(): String? = disclaimer

    private fun Int.toDrugError(): DrugError = when (this) {
        404 -> DrugError.NotFound
        429 -> DrugError.RateLimited
        else -> DrugError.Server(this)
    }
}
