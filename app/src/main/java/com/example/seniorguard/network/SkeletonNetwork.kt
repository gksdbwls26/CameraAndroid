package com.example.seniorguard.network

import com.example.seniorguard.network.api.SkeletonApi
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

/**
 * Retrofit 초기화 + API 인터페이스 바인딩 역할을 함.
 */
val contentType = "application/json".toMediaType()
val json = Json { ignoreUnknownKeys = true }
val retrofit = Retrofit.Builder()
    .baseUrl("http://테스트서버IP쓰세요:8000/")
    .addConverterFactory(json.asConverterFactory(contentType))
    .build()

object SkeletonApiService{
    val retrofitService : SkeletonApi by lazy{
        retrofit.create(SkeletonApi::class.java)
    }//객체로 선언해서, 서버 2개이상 사용시 추가
}
//val skeletonApi: SkeletonApi = retrofit.create(SkeletonApi::class.java)
