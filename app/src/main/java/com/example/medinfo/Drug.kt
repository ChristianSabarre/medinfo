package com.example.medinfo

// info for the ui
data class DrugCard(
    val basicInfo: BasicInfo,
    val purposeAndUsage: String,
    val sideEffectsAndWarnings: List<String>,
    val dosageInformation: DosageInfo
)

data class BasicInfo(
    val brandName: String,
    val genericName: String,
    val manufacturer: String
)

data class DosageInfo(
    val dosageText: String,
    val route: String
)

class DrugRepository { // api calls
    private val apiService = RetrofitInstance.openFdaApi // gets api service
// search coroutine (async stuff) function
    suspend fun searchByMedicineName(medicineName: String): Result<List<DrugCard>> {
        return try {
            val searchQuery = "patient.drug.medicinalproduct:\"$medicineName\"" // from the fda api; just formatting the api search query
            val response = apiService.searchDrugEvents(searchQuery, 50) // calls api to search drug events tas limit nya 50

            if (response.isSuccessful) { // if success yung response ng api gagawin syang drugcard objects (ung drugcard na ininitialize natin kanina)
                val drugEvents = response.body()?.results ?: emptyList()
                val drugCards = processDrugEvents(drugEvents, medicineName)
                Result.success(drugCards)
            } else {
                Result.failure(Exception("API call failed: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Network error: ${e.message}"))
        } // if there r network errors makaka catch
    }


    // function to convert the fda api events into drugcard objects. Makes us of MAPPING ung natutunan natin sa appdaet
    private fun processDrugEvents(events: List<DrugEvent>, searchedMedicine: String): List<DrugCard> {
        val drugMap = mutableMapOf<String, DrugCard>()

        // loops thru each event and drug info' filters drugs that match the searched medicine name
        events.forEach { event ->
            event.patient?.drug?.forEach { drugInfo ->
                val medicineName = drugInfo.medicinalproduct?.lowercase()
                if (medicineName != null &&
                    medicineName.contains(searchedMedicine.lowercase())) {

                    val key = drugInfo.openfda?.generic_name?.firstOrNull() // ex. if u search for ibuprofen then itll check if ibuprofen exists in the API then the key will ibuprofen
                        ?: drugInfo.medicinalproduct // if no generic name itll check the brand name so thats that
                        ?: "Unknown"
// val key creates a unique key for a specific drug
                    val existingCard = drugMap[key]
                    if (existingCard == null) {
                        drugMap[key] = createDrugCard(drugInfo, event) // create card if not yet existing in the map
                    } else {
                        // Update existing card with new information
                        drugMap[key] = updateDrugCard(existingCard, drugInfo, event)
                    }
                }
            }
        }

        return drugMap.values.toList()
    }

    // this func creates a new drugcard from the api data

    private fun createDrugCard(drugInfo: DrugInfo, event: DrugEvent): DrugCard {
        val reactions = event.patient?.reaction?.mapNotNull { it.reactionmeddrapt } ?: emptyList()
// tries to extract reactions from patient data
        return DrugCard(
            basicInfo = BasicInfo( // populating basic information
                brandName = drugInfo.openfda?.brand_name?.firstOrNull()
                    ?: drugInfo.medicinalproduct
                    ?: "Unknown",
                genericName = drugInfo.openfda?.generic_name?.firstOrNull()
                    ?: drugInfo.activesubstance?.activesubstancename
                    ?: "Unknown",
                manufacturer = drugInfo.openfda?.manufacturer_name?.firstOrNull()
                    ?: "Unknown"
            ),
            purposeAndUsage = drugInfo.drugindication ?: "Not specified",
            sideEffectsAndWarnings = reactions.take(10).distinct(),
            dosageInformation = DosageInfo(
                dosageText = drugInfo.drugdosagetext ?: "Not specified",
                route = drugInfo.drugadministrationroute
                    ?: drugInfo.openfda?.route?.firstOrNull()
                    ?: "Unknown"
            )
        )
    }

    // lastly a function merge new info to existing cards.

    private fun updateDrugCard(existing: DrugCard, drugInfo: DrugInfo, event: DrugEvent): DrugCard {
        val newReactions = event.patient?.reaction?.mapNotNull { it.reactionmeddrapt } ?: emptyList()
        val combinedReactions = (existing.sideEffectsAndWarnings + newReactions).distinct()

        return existing.copy(
            sideEffectsAndWarnings = combinedReactions.take(15),
            purposeAndUsage = if (existing.purposeAndUsage == "Not specified") {
                drugInfo.drugindication ?: existing.purposeAndUsage
            } else existing.purposeAndUsage,
            dosageInformation = if (existing.dosageInformation.dosageText == "Not specified") {
                existing.dosageInformation.copy(
                    dosageText = drugInfo.drugdosagetext ?: existing.dosageInformation.dosageText,
                    route = drugInfo.drugadministrationroute ?: existing.dosageInformation.route
                )
            } else existing.dosageInformation
        )
    }
}