package com.example.seniorguard.network

import android.util.Log
import com.example.seniorguard.data.model.SkeletonData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

fun sendSkeletonToServer(skeleton: SkeletonData) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val response = SkeletonApiService.retrofitService.sendSkeleton(skeleton)
            if (response.isSuccessful) {
                Log.d("Server", "전송 성공")
            } else {
                Log.e("Server", "전송 실패: ${response.code()}")
            }
        } catch (e: Exception) {
            Log.e("Server", "에러 발생: ${e.message}")
        }
    }
}
