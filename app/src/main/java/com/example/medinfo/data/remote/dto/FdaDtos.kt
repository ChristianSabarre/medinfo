package com.example.medinfo.data.remote.dto

/**
 * Wire format for `https://api.fda.gov/drug/event.json`.
 *
 * Everything is nullable on purpose: FAERS reports are submitted by manufacturers, clinicians and
 * the public, and most fields are absent from any given report. The `= null` defaults are for
 * constructing these in tests — Gson populates via reflection and ignores them at runtime.
 */
data class FdaApiResponse(
    val meta: ApiMeta? = null,
    val results: List<DrugEvent>? = null,
)

data class ApiMeta(
    val disclaimer: String? = null,
    val terms: String? = null,
    val license: String? = null,
    val last_updated: String? = null,
    val results: ApiResults? = null,
)

data class ApiResults(
    val skip: Int? = null,
    val limit: Int? = null,
    val total: Int? = null,
)

data class DrugEvent(
    val safetyreportversion: String? = null,
    val safetyreportid: String? = null,
    val primarysource: PrimarySource? = null,
    val patient: Patient? = null,
    val reporttype: String? = null,
    val receiptdate: String? = null,
    val transmissiondate: String? = null,
)

data class PrimarySource(
    val reportercountry: String? = null,
    val qualification: String? = null,
)

data class Patient(
    val patientonsetage: String? = null,
    val patientonsetageunit: String? = null,
    val patientsex: String? = null,
    val patientweight: String? = null,
    val drug: List<DrugInfo>? = null,
    val reaction: List<Reaction>? = null,
)

data class DrugInfo(
    val drugcharacterization: String? = null,
    val medicinalproduct: String? = null,
    val drugbatchnumb: String? = null,
    val drugauthorizationnumb: String? = null,
    val drugstructuredosagenumb: String? = null,
    val drugstructuredosageunit: String? = null,
    val drugseparatedosagenumb: String? = null,
    val drugintervaldosagedefinition: String? = null,
    val drugdosagetext: String? = null,
    val drugadministrationroute: String? = null,
    val drugindication: String? = null,
    val drugstartdate: String? = null,
    val drugenddate: String? = null,
    val actiondrug: String? = null,
    val activesubstance: ActiveSubstance? = null,
    val openfda: OpenFda? = null,
)

data class ActiveSubstance(
    val activesubstancename: String? = null,
)

data class OpenFda(
    val application_number: List<String>? = null,
    val brand_name: List<String>? = null,
    val generic_name: List<String>? = null,
    val manufacturer_name: List<String>? = null,
    val product_ndc: List<String>? = null,
    val product_type: List<String>? = null,
    val route: List<String>? = null,
    val substance_name: List<String>? = null,
    val rxcui: List<String>? = null,
    val spl_id: List<String>? = null,
    val spl_set_id: List<String>? = null,
    val package_ndc: List<String>? = null,
    val unii: List<String>? = null,
)

data class Reaction(
    val reactionmeddrapt: String? = null,
    val reactionmeddraversionpt: String? = null,
    val reactionoutcome: String? = null,
)
