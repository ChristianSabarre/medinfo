package com.example.medinfo

import com.example.medinfo.domain.model.BasicInfo
import com.example.medinfo.domain.model.DosageInfo
import com.example.medinfo.domain.model.DrugCard
import com.example.medinfo.domain.model.DrugResult
import com.example.medinfo.domain.repository.DrugRepository
import com.example.medinfo.domain.model.ReactionOutcome
import com.example.medinfo.domain.model.ReportedReaction

/**
 * Hand-rolled fake rather than a mocking library: the interface is three methods, and this keeps
 * the test dependencies to JUnit plus coroutines-test.
 */
class FakeDrugRepository : DrugRepository {

    var nextResult: DrugResult<List<DrugCard>> = DrugResult.Success(emptyList())
    var searchCount: Int = 0
        private set
    var lastQuery: String? = null
        private set

    override suspend fun searchByMedicineName(medicineName: String): DrugResult<List<DrugCard>> {
        searchCount++
        lastQuery = medicineName
        return nextResult
    }

    override fun cachedDrug(id: String): DrugCard? =
        (nextResult as? DrugResult.Success)?.data?.firstOrNull { it.id == id }

    override fun lastDisclaimer(): String? = "Test disclaimer"
}

fun drugCard(
    id: String = "ibuprofen",
    brandName: String = "Advil",
    reactions: List<ReportedReaction> = emptyList(),
) = DrugCard(
    id = id,
    basicInfo = BasicInfo(
        brandName = brandName,
        genericName = "Ibuprofen",
        manufacturer = "Test Labs",
    ),
    purposeAndUsage = "Pain",
    reportedReactions = reactions,
    dosageInformation = DosageInfo(dosageText = "200mg", route = "Oral"),
    reportCount = 1,
)

fun reaction(
    term: String,
    outcome: ReactionOutcome = ReactionOutcome.Unknown,
    count: Int = 1,
) = ReportedReaction(term = term, outcome = outcome, reportCount = count)
