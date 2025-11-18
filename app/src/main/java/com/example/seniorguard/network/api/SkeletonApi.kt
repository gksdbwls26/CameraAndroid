package com.example.seniorguard.network.api


import com.example.seniorguard.data.model.SkeletonData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface SkeletonApi {
    @POST("/skeleton")
    suspend fun sendSkeleton(@Body skeleton: SkeletonData): Response<Unit>
}