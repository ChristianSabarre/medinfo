package com.example.medinfo

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenFdaApiService {
    @GET("drug/event.json")
    suspend fun searchDrugEvents(
        @Query("search") searchQuery: String,
        @Query("limit") limit: Int = 100
    ): Response<FdaApiResponse>
}

data class FdaApiResponse(
    val meta: ApiMeta?,
    val results: List<DrugEvent>?
)

data class ApiMeta(
    val disclaimer: String?,
    val terms: String?,
    val license: String?,
    val last_updated: String?,
    val results: ApiResults?
)

data class ApiResults(
    val skip: Int?,
    val limit: Int?,
    val total: Int?
)

data class DrugEvent(
    val safetyreportversion: String?,
    val safetyreportid: String?,
    val primarysource: PrimarySource?,
    val patient: Patient?,
    val reporttype: String?,
    val receiptdate: String?,
    val transmissiondate: String?
)

data class PrimarySource(
    val reportercountry: String?,
    val qualification: String?
)

data class Patient(
    val patientonsetage: String?,
    val patientonsetageunit: String?,
    val patientsex: String?,
    val patientweight: String?,
    val drug: List<DrugInfo>?,
    val reaction: List<Reaction>?
)

data class DrugInfo(
    val drugcharacterization: String?,
    val medicinalproduct: String?, // This is the drug name
    val drugbatchnumb: String?,
    val drugauthorizationnumb: String?,
    val drugstructuredosagenumb: String?,
    val drugstructuredosageunit: String?,
    val drugseparatedosagenumb: String?,
    val drugintervaldosagedefinition: String?,
    val drugdosagetext: String?,
    val drugadministrationroute: String?,
    val drugindication: String?,
    val drugstartdate: String?,
    val drugenddate: String?,
    val actiondrug: String?,
    val activesubstance: ActiveSubstance?,
    val openfda: OpenFda?
)

data class ActiveSubstance(
    val activesubstancename: String?
)

data class OpenFda(
    val application_number: List<String>?,
    val brand_name: List<String>?,
    val generic_name: List<String>?,
    val manufacturer_name: List<String>?,
    val product_ndc: List<String>?,
    val product_type: List<String>?,
    val route: List<String>?,
    val substance_name: List<String>?,
    val rxcui: List<String>?,
    val spl_id: List<String>?,
    val spl_set_id: List<String>?,
    val package_ndc: List<String>?,
    val unii: List<String>?
)

data class Reaction(
    val reactionmeddrapt: String?,
    val reactionmeddraversionpt: String?,
    val reactionoutcome: String?
)
// all galing sa fda api :>