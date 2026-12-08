package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class OpenErApiResponse(
  val result: String? = null,
  @Json(name = "base_code") val baseCode: String? = null,
  val rates: Map<String, Double>? = null,
)

@JsonClass(generateAdapter = true)
data class FrankfurterResponse(
  val amount: Double? = null,
  val base: String? = null,
  val date: String? = null,
  val rates: Map<String, Double>? = null,
)

interface OpenErApiService {
  @GET("v6/latest/USD") suspend fun getLatestUsdRates(): OpenErApiResponse
}

interface FrankfurterApiService {
  @GET("latest") suspend fun getLatestRates(@Query("from") base: String = "USD"): FrankfurterResponse
}

object CurrencyNetworkClient {
  private val okHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(8, TimeUnit.SECONDS)
      .readTimeout(8, TimeUnit.SECONDS)
      .build()
  }

  private val moshi: Moshi by lazy { Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build() }

  val openErApi: OpenErApiService by lazy {
    Retrofit.Builder()
      .baseUrl("https://open.er-api.com/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(OpenErApiService::class.java)
  }

  val frankfurterApi: FrankfurterApiService by lazy {
    Retrofit.Builder()
      .baseUrl("https://api.frankfurter.app/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(FrankfurterApiService::class.java)
  }
}
