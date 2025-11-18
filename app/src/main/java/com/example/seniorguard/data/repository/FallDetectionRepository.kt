package com.example.seniorguard.data.repository

import com.example.seniorguard.data.model.SkeletonData
import javax.inject.Inject

class FallDetectionRepository @Inject constructor() {
    fun analyzeSkeleton(data: SkeletonData): Boolean {
        // 임시 로직: 항상 false 반환
        return false
    }
}