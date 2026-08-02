package com.example.medinfo.domain.model

/**
 * A single medicine, aggregated from every openFDA adverse-event report that mentioned it.
 *
 * Note that this is assembled from FAERS *reports*, not from official labelling: a reaction
 * appearing here means somebody reported it while taking the drug, not that the drug caused it.
 */
data class DrugCard(
    val id: String,
    val basicInfo: BasicInfo,
    val purposeAndUsage: String?,
    val reportedReactions: List<ReportedReaction>,
    val dosageInformation: DosageInfo,
    /** How many distinct safety reports contributed to this card. */
    val reportCount: Int,
) {
    val displayName: String
        get() = basicInfo.brandName.ifBlank { basicInfo.genericName }

    /** Reactions whose worst recorded outcome was serious, most severe first. */
    val seriousReactions: List<ReportedReaction>
        get() = reportedReactions.filter { it.outcome.isSerious }
}

data class BasicInfo(
    val brandName: String,
    val genericName: String,
    val manufacturer: String,
)

data class DosageInfo(
    val dosageText: String?,
    val route: String?,
)

/**
 * A reaction term reported against a drug, with the worst outcome recorded across all the
 * reports that mentioned it and how often it came up.
 */
data class ReportedReaction(
    val term: String,
    val outcome: ReactionOutcome,
    val reportCount: Int,
)

/**
 * openFDA `reactionoutcome` codes.
 *
 * The original app parsed this field and then discarded it, which is why side effects had to be
 * truncated arbitrarily. Ranking by severity means the two warnings we surface are the two that
 * actually matter.
 */
enum class ReactionOutcome(val severityRank: Int, val label: String) {
    Fatal(5, "Fatal"),
    NotRecovered(4, "Not recovered"),
    RecoveredWithSequelae(3, "Recovered with lasting effects"),
    Recovering(2, "Recovering"),
    Recovered(1, "Recovered"),
    Unknown(0, "Outcome unknown");

    val isSerious: Boolean
        get() = severityRank >= RecoveredWithSequelae.severityRank

    companion object {
        fun fromCode(code: String?): ReactionOutcome = when (code) {
            "1" -> Recovered
            "2" -> Recovering
            "3" -> NotRecovered
            "4" -> RecoveredWithSequelae
            "5" -> Fatal
            else -> Unknown
        }
    }
}
