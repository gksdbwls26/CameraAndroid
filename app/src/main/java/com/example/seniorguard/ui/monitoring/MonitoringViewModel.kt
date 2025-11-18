package com.example.seniorguard.ui.monitoring

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.seniorguard.camera.CameraManager
import com.example.seniorguard.data.model.SkeletonData
import com.example.seniorguard.data.repository.FallDetectionRepository
import com.example.seniorguard.mediapipe.PoseLandmarkerHelper
import com.example.seniorguard.network.sendSkeletonToServer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 실시간 골격 데이터를 UI에 전달하는 ViewModel
 */
@HiltViewModel
class MonitoringViewModel @Inject constructor(
    private val repository: FallDetectionRepository
) : ViewModel(), PoseLandmarkerHelper.LandmarkerListener{

    // 골격 상태를 Compose UI에 전달
    private val _skeletonState = MutableStateFlow(SkeletonData.empty())
    val skeletonState: StateFlow<SkeletonData> = _skeletonState.asStateFlow()
    private lateinit var cameraManager: CameraManager
    private lateinit var poseHelper: PoseLandmarkerHelper
    /*
    private val analyzer = ImageAnalysis.Analyzer { imageProxy ->
        poseHelper.detectLiveStream(imageProxy, isFrontCamera = false)
    }
    */


    private var previewView: PreviewView? = null

    fun setPreviewView(view: PreviewView) {
        previewView = view
    }
    fun startCamera(context: Context, lifecycleOwner: LifecycleOwner) {
        if (previewView == null) {
            Log.e("MonitoringViewModel", "previewView가 설정되지 않았습니다.")
            return
        }
        poseHelper = PoseLandmarkerHelper(
            runningMode = com.google.mediapipe.tasks.vision.core.RunningMode.LIVE_STREAM,
            context = context,
            poseLandmarkerHelperListener = this
        )

        val analyzer = ImageAnalysis.Analyzer { imageProxy ->
            cameraManager.detectLiveStreamSafely(imageProxy, isFrontCamera = false)
        }
        /*
        //권한 문제로 인해 여기에 작성. 나중에 다시보기
        val analyzer = ImageAnalysis.Analyzer { imageProxy ->
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED
            ) {
                poseHelper.detectLiveStream(imageProxy, isFrontCamera = false)
            } else {
                Log.w("Analyzer", "카메라 권한 없음. 프레임 분석 중단")
                imageProxy.close()
            }
        }
         */
        // CameraManager 초기화
        cameraManager = CameraManager(
            context = context,
            lifecycleOwner = lifecycleOwner,
            previewView = previewView!!,
            poseLandmarkerHelper = poseHelper,
            frameAnalyzer = analyzer
        )

        cameraManager.startCamera()
    }
    fun shutdownCamera() {
        if (::cameraManager.isInitialized) {
            cameraManager.shutdown()
        }
    }

    //preview null 막기위해 camerapreview와 연관
    fun onPreviewReady(context: Context, lifecycleOwner: LifecycleOwner) {
        if (previewView != null) {
            startCamera(context, lifecycleOwner)
        } else {
            Log.e("MonitoringViewModel", "PreviewView가 아직 준비되지 않았습니다.")
        }
    }


    override fun onSkeleton(skeleton: SkeletonData) {
        updateSkeleton(skeleton)
    }
    fun updateSkeleton(skeleton: SkeletonData) {
        _skeletonState.value = skeleton
        sendSkeletonToServer(skeleton)

        //viewModelScope.launch {sendSkeletonToServer(skeleton)}
    }
    override fun onResults(resultBundle: PoseLandmarkerHelper.ResultBundle) {
        // 필요 없으면 비워두거나 로그만 찍어도 됨
        // 예: Log.d("ViewModel", "onResults called but unused")
    }
    override fun onError(error: String, errorCode: Int) {
        // 에러 처리
    }

}
