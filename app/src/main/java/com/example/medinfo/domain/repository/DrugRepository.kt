package com.example.medinfo.domain.repository

import com.example.medinfo.domain.model.DrugCard
import com.example.medinfo.domain.model.DrugResult

interface DrugRepository {

    /** Searches openFDA adverse-event reports for [medicineName]. */
    suspend fun searchByMedicineName(medicineName: String): DrugResult<List<DrugCard>>

    /**
     * Looks up a card from the most recent search by [id].
     *
     * The detail screen navigates by id rather than passing the whole [DrugCard] through the
     * back stack, so it needs somewhere to resolve that id against.
     */
    fun cachedDrug(id: String): DrugCard?

    /** The openFDA disclaimer attached to the last successful response, if any. */
    fun lastDisclaimer(): String?
}
