package com.example.medinfo.data.remote

import com.example.medinfo.data.remote.dto.FdaApiResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenFdaApiService {

    @GET("drug/event.json")
    suspend fun searchDrugEvents(
        @Query("search") searchQuery: String,
        @Query("limit") limit: Int = DEFAULT_LIMIT,
    ): Response<FdaApiResponse>

    companion object {
        const val BASE_URL = "https://api.fda.gov/"
        const val DEFAULT_LIMIT = 50
    }
}
