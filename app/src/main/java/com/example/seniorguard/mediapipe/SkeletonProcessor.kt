package com.example.seniorguard.mediapipe


import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import com.example.seniorguard.data.model.SkeletonData

/**
 * MediaPipe의 PoseLandmarkerResult를 앱에서 사용할 수 있는 SkeletonData로 변환
 */
class SkeletonProcessor {

    /**
     * MediaPipe 결과를 SkeletonData로 변환
     * - 여러 사람 중 첫 번째 사람만 처리
     */
    fun process(result: PoseLandmarkerResult): SkeletonData {
        val landmarks = result.landmarks().firstOrNull() ?: return SkeletonData.empty()

        val jointList = landmarks.map { landmark ->
            SkeletonData.Joint(
                x = landmark.x(),
                y = landmark.y(),
                z = landmark.z(),
                visibility = landmark.visibility().orElse(null)
            )
        }

        return SkeletonData(joints = jointList)
    }
}
