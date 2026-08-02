package com.example.medinfo.data.mapper

import com.example.medinfo.data.remote.dto.DrugEvent
import com.example.medinfo.data.remote.dto.DrugInfo
import com.example.medinfo.data.remote.dto.OpenFda
import com.example.medinfo.data.remote.dto.Patient
import com.example.medinfo.data.remote.dto.Reaction
import com.example.medinfo.domain.model.ReactionOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DrugCardMapperTest {

    @Test
    fun `returns nothing when the search term is blank`() {
        val result = DrugCardMapper.mapEvents(listOf(event("Advil")), "  ")

        assertTrue(result.isEmpty())
    }

    @Test
    fun `ignores drugs that do not match the search term`() {
        val events = listOf(
            event("Advil", genericName = "Ibuprofen"),
            event("Tylenol", genericName = "Acetaminophen"),
        )

        val result = DrugCardMapper.mapEvents(events, "advil")

        assertEquals(1, result.size)
        assertEquals("Ibuprofen", result.single().basicInfo.genericName)
    }

    @Test
    fun `matches case insensitively and on substrings`() {
        val result = DrugCardMapper.mapEvents(listOf(event("ADVIL LIQUI-GELS")), "advil")

        assertEquals(1, result.size)
    }

    @Test
    fun `groups reports for the same generic name into one card`() {
        val events = listOf(
            event("Advil", genericName = "Ibuprofen", reportId = "1"),
            event("Advil Migraine", genericName = "Ibuprofen", reportId = "2"),
        )

        val result = DrugCardMapper.mapEvents(events, "advil")

        assertEquals(1, result.size)
        assertEquals(2, result.single().reportCount)
    }

    @Test
    fun `counts how often each reaction was reported`() {
        val events = listOf(
            event("Advil", reactions = listOf("Nausea" to "1", "Headache" to "1"), reportId = "1"),
            event("Advil", reactions = listOf("Nausea" to "1"), reportId = "2"),
        )

        val reactions = DrugCardMapper.mapEvents(events, "advil").single().reportedReactions

        assertEquals(2, reactions.first { it.term == "Nausea" }.reportCount)
        assertEquals(1, reactions.first { it.term == "Headache" }.reportCount)
    }

    @Test
    fun `keeps the worst outcome seen for a reaction across reports`() {
        val events = listOf(
            event("Advil", reactions = listOf("Nausea" to "1"), reportId = "1"),
            event("Advil", reactions = listOf("Nausea" to "5"), reportId = "2"),
        )

        val nausea = DrugCardMapper.mapEvents(events, "advil")
            .single().reportedReactions.single { it.term == "Nausea" }

        assertEquals(ReactionOutcome.Fatal, nausea.outcome)
    }

    @Test
    fun `ranks reactions by severity first, then by report count`() {
        val events = listOf(
            // Reported three times, but the patient recovered.
            event("Advil", reactions = listOf("Nausea" to "1"), reportId = "1"),
            event("Advil", reactions = listOf("Nausea" to "1"), reportId = "2"),
            event("Advil", reactions = listOf("Nausea" to "1"), reportId = "3"),
            // Reported once, but fatal.
            event("Advil", reactions = listOf("Cardiac arrest" to "5"), reportId = "4"),
        )

        val reactions = DrugCardMapper.mapEvents(events, "advil").single().reportedReactions

        assertEquals("Cardiac arrest", reactions.first().term)
        assertEquals("Nausea", reactions[1].term)
    }

    @Test
    fun `only outcomes of sequelae or worse count as serious`() {
        val events = listOf(
            event(
                "Advil",
                reactions = listOf(
                    "Recovered" to "1",
                    "Recovering" to "2",
                    "Not recovered" to "3",
                    "Sequelae" to "4",
                    "Fatal" to "5",
                ),
            )
        )

        val serious = DrugCardMapper.mapEvents(events, "advil").single().seriousReactions

        assertEquals(listOf("Fatal", "Not recovered", "Sequelae"), serious.map { it.term })
    }

    @Test
    fun `first non-blank value wins and later reports only fill gaps`() {
        val events = listOf(
            event("Advil", manufacturer = null, indication = "Pain", reportId = "1"),
            event("Advil", manufacturer = "Pfizer", indication = "Fever", reportId = "2"),
        )

        val card = DrugCardMapper.mapEvents(events, "advil").single()

        assertEquals("Pfizer", card.basicInfo.manufacturer)
        assertEquals("Pain", card.purposeAndUsage)
    }

    @Test
    fun `falls back to Unknown when a field is absent from every report`() {
        val events = listOf(event("Advil", manufacturer = null, indication = null))

        val card = DrugCardMapper.mapEvents(events, "advil").single()

        assertEquals("Unknown", card.basicInfo.manufacturer)
        assertNull(card.purposeAndUsage)
    }

    @Test
    fun `generates route-safe ids`() {
        val result = DrugCardMapper.mapEvents(
            listOf(event("Advil/Ibuprofen 200mg", genericName = "IBUPROFEN & CAFFEINE")),
            "advil",
        )

        assertEquals("ibuprofen-caffeine", result.single().id)
    }

    @Test
    fun `disambiguates ids that would otherwise collide`() {
        val events = listOf(
            event("Advil", genericName = "Ibuprofen!", reportId = "1"),
            event("Advil", genericName = "Ibuprofen?", reportId = "2"),
        )

        val ids = DrugCardMapper.mapEvents(events, "advil").map { it.id }

        assertEquals(listOf("ibuprofen", "ibuprofen-2"), ids)
        assertEquals(2, ids.toSet().size)
    }

    @Test
    fun `skips reactions with blank terms`() {
        val events = listOf(
            event("Advil", reactions = listOf("Nausea" to "1", "" to "1", "   " to "1"))
        )

        val reactions = DrugCardMapper.mapEvents(events, "advil").single().reportedReactions

        assertEquals(listOf("Nausea"), reactions.map { it.term })
    }

    private fun event(
        medicinalProduct: String,
        genericName: String? = "Ibuprofen",
        manufacturer: String? = "Test Labs",
        indication: String? = "Pain",
        reactions: List<Pair<String, String>> = emptyList(),
        reportId: String = "report-1",
    ) = DrugEvent(
        safetyreportid = reportId,
        patient = Patient(
            drug = listOf(
                DrugInfo(
                    medicinalproduct = medicinalProduct,
                    drugindication = indication,
                    drugdosagetext = "200mg",
                    drugadministrationroute = "Oral",
                    openfda = OpenFda(
                        brand_name = listOf(medicinalProduct),
                        generic_name = genericName?.let { listOf(it) },
                        manufacturer_name = manufacturer?.let { listOf(it) },
                    ),
                )
            ),
            reaction = reactions.map { (term, outcome) ->
                Reaction(reactionmeddrapt = term, reactionoutcome = outcome)
            },
        ),
    )
}
