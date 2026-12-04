package com.dev.linguafree.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

data class TranslationResponse(
    val responseData: ResponseData?
)

data class ResponseData(
    val translatedText: String?
)

interface TranslationApiService {
    @GET("get")
    suspend fun translate(
        @Query("q") text: String,
        @Query("langpair") langPair: String // e.g. "en|es" or "en|hi"
    ): TranslationResponse
}
