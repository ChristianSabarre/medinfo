package com.example.medinfo.data.mapper

import com.example.medinfo.data.remote.dto.DrugEvent
import com.example.medinfo.data.remote.dto.DrugInfo
import com.example.medinfo.domain.model.BasicInfo
import com.example.medinfo.domain.model.DosageInfo
import com.example.medinfo.domain.model.DrugCard
import com.example.medinfo.domain.model.ReactionOutcome
import com.example.medinfo.domain.model.ReportedReaction

private const val UNKNOWN = "Unknown"

private val DASH_RUN = Regex("-+")

/**
 * Folds a page of FAERS reports into one [DrugCard] per distinct medicine.
 *
 * Pure and Android-free so it can be unit tested on the JVM — see `DrugCardMapperTest`.
 */
object DrugCardMapper {

    fun mapEvents(events: List<DrugEvent>, searchedMedicine: String): List<DrugCard> {
        val needle = searchedMedicine.trim().lowercase()
        if (needle.isEmpty()) return emptyList()

        val accumulators = LinkedHashMap<String, DrugAccumulator>()

        events.forEachIndexed { index, event ->
            val reportId = event.safetyreportid ?: "index-$index"
            val reactions = event.patient?.reaction.orEmpty()

            event.patient?.drug.orEmpty().forEach { drugInfo ->
                val product = drugInfo.medicinalproduct?.lowercase() ?: return@forEach
                if (!product.contains(needle)) return@forEach

                val key = drugInfo.openfda?.generic_name?.firstNonBlank()
                    ?: drugInfo.medicinalproduct?.takeIf { it.isNotBlank() }
                    ?: UNKNOWN

                val accumulator = accumulators.getOrPut(key) { DrugAccumulator(key) }
                accumulator.absorb(drugInfo, reportId)

                reactions.forEach { reaction ->
                    val term = reaction.reactionmeddrapt?.trim()
                    if (!term.isNullOrBlank()) {
                        accumulator.absorbReaction(
                            term = term,
                            outcome = ReactionOutcome.fromCode(reaction.reactionoutcome),
                        )
                    }
                }
            }
        }

        val usedIds = mutableSetOf<String>()
        return accumulators.values.map { it.toDrugCard(usedIds) }
    }
}

private fun List<String>?.firstNonBlank(): String? = this?.firstOrNull { it.isNotBlank() }

/**
 * Turns a drug key into something safe to put in a navigation route.
 *
 * Using a slug rather than the raw name avoids having to URL-encode names containing slashes or
 * spaces on the way into the back stack. [usedIds] carries state across one mapping pass so two
 * names that slugify identically still get distinct ids.
 */
private fun slugify(raw: String, usedIds: MutableSet<String>): String {
    val base = raw.lowercase()
        .map { if (it.isLetterOrDigit()) it else '-' }
        .joinToString("")
        .replace(DASH_RUN, "-")
        .trim('-')
        .ifBlank { "drug" }

    if (usedIds.add(base)) return base

    var suffix = 2
    while (!usedIds.add("$base-$suffix")) suffix++
    return "$base-$suffix"
}

private class DrugAccumulator(private val key: String) {
    private var brandName: String? = null
    private var genericName: String? = null
    private var manufacturer: String? = null
    private var indication: String? = null
    private var dosageText: String? = null
    private var route: String? = null

    private val reportIds = mutableSetOf<String>()
    private val reactions = LinkedHashMap<String, ReactionAccumulator>()

    fun absorb(drugInfo: DrugInfo, reportId: String) {
        reportIds += reportId

        // First non-blank value wins: later reports only fill gaps, they never overwrite.
        brandName = brandName
            ?: drugInfo.openfda?.brand_name?.firstNonBlank()
            ?: drugInfo.medicinalproduct?.takeIf { it.isNotBlank() }
        genericName = genericName
            ?: drugInfo.openfda?.generic_name?.firstNonBlank()
            ?: drugInfo.activesubstance?.activesubstancename?.takeIf { it.isNotBlank() }
        manufacturer = manufacturer
            ?: drugInfo.openfda?.manufacturer_name?.firstNonBlank()
        indication = indication
            ?: drugInfo.drugindication?.takeIf { it.isNotBlank() }
        dosageText = dosageText
            ?: drugInfo.drugdosagetext?.takeIf { it.isNotBlank() }
        route = route
            ?: drugInfo.drugadministrationroute?.takeIf { it.isNotBlank() }
            ?: drugInfo.openfda?.route?.firstNonBlank()
    }

    fun absorbReaction(term: String, outcome: ReactionOutcome) {
        val accumulator = reactions.getOrPut(term.lowercase()) { ReactionAccumulator(term) }
        accumulator.count++
        if (outcome.severityRank > accumulator.worstOutcome.severityRank) {
            accumulator.worstOutcome = outcome
        }
    }

    fun toDrugCard(usedIds: MutableSet<String>): DrugCard = DrugCard(
        id = slugify(key, usedIds),
        basicInfo = BasicInfo(
            brandName = brandName ?: UNKNOWN,
            genericName = genericName ?: UNKNOWN,
            manufacturer = manufacturer ?: UNKNOWN,
        ),
        purposeAndUsage = indication,
        reportedReactions = reactions.values
            .map { ReportedReaction(it.term, it.worstOutcome, it.count) }
            // Worst outcome first, then most frequently reported. This replaces the old
            // `take(2)`, which surfaced whichever reactions happened to arrive first.
            .sortedWith(
                compareByDescending<ReportedReaction> { it.outcome.severityRank }
                    .thenByDescending { it.reportCount }
                    .thenBy { it.term }
            ),
        dosageInformation = DosageInfo(dosageText = dosageText, route = route),
        reportCount = reportIds.size,
    )
}

private class ReactionAccumulator(val term: String) {
    var count: Int = 0
    var worstOutcome: ReactionOutcome = ReactionOutcome.Unknown
}
