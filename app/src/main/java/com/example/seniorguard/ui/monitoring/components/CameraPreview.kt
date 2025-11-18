package com.example.seniorguard.ui.monitoring.components


import android.view.ViewGroup
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.seniorguard.ui.monitoring.MonitoringViewModel

/**
 * CameraX의 PreviewView를 Compose에서 보여주는 Composable
 * - AndroidView를 사용하여 기존 View 시스템과 연결
 * - MediaPipe와 연동 시 PreviewView를 Surface로 사용
 */
@Composable
fun CameraPreview(
    viewModel: MonitoringViewModel,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        factory = { context ->
            // CameraX의 프리뷰를 위한 View 생성
            PreviewView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                // MediaPipe 연동 시 이 View를 Surface로 사용
                scaleType = PreviewView.ScaleType.FILL_CENTER

                // ViewModel에 PreviewView 전달
                //viewModel.setPreviewView(this)
                // View가 attach된 후에 ViewModel에 전달
                // View가 attach된 후 안전하게 ViewModel에 전달
                post {
                    viewModel.setPreviewView(this)
                    // 여기서 바로 카메라 시작까지 연결해도 됨
                    viewModel.onPreviewReady(context, lifecycleOwner)
                }
            }
        },
        modifier = modifier.fillMaxSize() // 화면 전체에 프리뷰 표시
    )
}
