package com.example.seniorguard.camera


import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import com.example.seniorguard.mediapipe.PoseLandmarkerHelper

/**
 * CameraX를 초기화하고 PreviewView에 연결하는 클래스
 * - 프레임 분석기(FrameAnalyzer)를 설정하여 MediaPipe로 전달 가능
 */
class CameraManager(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val previewView: PreviewView,
    private val poseLandmarkerHelper: PoseLandmarkerHelper,
    private val frameAnalyzer: ImageAnalysis.Analyzer
    //private val frameAnalyzer: FrameAnalyzer // 프레임 처리기 (MediaPipe로 전달)
) {

    private lateinit var cameraExecutor: ExecutorService

    /**
     * 카메라를 시작하는 함수
     * - PreviewView에 영상 출력
     * - 프레임 분석기 연결
     */

    fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            // 후면 카메라 선택
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            /*// 프리뷰 설정
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

             */
            val preview = Preview.Builder().build()

            previewView.post {
                preview.setSurfaceProvider(previewView.surfaceProvider)
            }

            // 프레임 분석기 설정
            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST) // 최신 프레임만 처리
                .build()
                .also {
                    it.setAnalyzer(getCameraExecutor(), frameAnalyzer)
                }

            try {
                // 기존 카메라 세션 제거 후 새로 바인딩
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageAnalysis
                )
            } catch (e: Exception) {
                Log.e("CameraManager", "카메라 바인딩 실패: ${e.message}")
            }

        }, ContextCompat.getMainExecutor(context))
    }

    /**
     * 프레임 분석을 위한 Executor 반환
     */
    private fun getCameraExecutor(): ExecutorService {
        if (!::cameraExecutor.isInitialized) {
            cameraExecutor = Executors.newSingleThreadExecutor()
        }
        return cameraExecutor
    }


     //카메라 종료 시 Executor도 종료
    fun shutdown() {
        if (::cameraExecutor.isInitialized) {
            cameraExecutor.shutdown()
        }
    }


    fun detectLiveStreamSafely(imageProxy: ImageProxy, isFrontCamera: Boolean) {
        if (!hasCameraPermission()) {
            Log.w("CameraManager", "카메라 권한 없음. 프레임 분석 중단")
            imageProxy.close()
            return
        }

        poseLandmarkerHelper.detectLiveStream(imageProxy, isFrontCamera)
    }

    fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

}
