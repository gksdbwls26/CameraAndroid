package com.example.seniorguard.network

import com.example.seniorguard.network.api.SkeletonApi
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

val contentType = "application/json".toMediaType()
val json = Json { ignoreUnknownKeys = true }
val retrofit = Retrofit.Builder()
    .baseUrl("http://192.168.0.19:8000/")
    .addConverterFactory(json.asConverterFactory(contentType))
    .build()

object SkeletonApiService{
    val retrofitService : SkeletonApi by lazy{
        retrofit.create(SkeletonApi::class.java)
    }
}
//val skeletonApi: SkeletonApi = retrofit.create(SkeletonApi::class.java)
