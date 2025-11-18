package com.example.seniorguard.ui.monitoring

import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
//import androidx.compose.ui.platform.LocalLifecycleOwner//compose다운그레이드시 사용
import androidx.lifecycle.compose.LocalLifecycleOwner //compose가 최신버전이어야 사용가능
import com.example.seniorguard.ui.monitoring.components.CameraPreview
import com.example.seniorguard.ui.monitoring.components.SkeletonOverlay

// Compose 기본
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.collectAsState
//import androidx.compose.runtime.getValue

// Compose UI
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.fillMaxSize

import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState


// Lifecycle

import androidx.lifecycle.LifecycleOwner
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.platform.LocalLifecycleOwner



// MediaPipe
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult

// 프로젝트 내부
import com.example.seniorguard.ui.monitoring.MonitoringViewModel
import com.example.seniorguard.ui.monitoring.components.CameraPreview
import com.example.seniorguard.ui.monitoring.components.SkeletonOverlay
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.shouldShowRationale

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MonitoringScreen(
    viewModel: MonitoringViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)

    //누수방지 위해 카메라 종료
    DisposableEffect(Unit) {
        onDispose {
            viewModel.shutdownCamera()
        }
    }
    // UI 구성
    Box(modifier = Modifier.fillMaxSize()) {
        CameraPreview(viewModel = viewModel)

        val skeleton by viewModel.skeletonState.collectAsState()
        SkeletonOverlay(skeleton = skeleton)
        /*
        val resultBundle by viewModel.resultBundle.collectAsState()

        if (resultBundle != null) {
            SkeletonOverlay(
                result = resultBundle!!.results.firstOrNull(),
                imageWidth = resultBundle!!.inputImageWidth,
                imageHeight = resultBundle!!.inputImageHeight,
                runningMode = RunningMode.LIVE_STREAM
            )
        }

         */
    }

    /*
    // 권한 요청 및 카메라 시작
    LaunchedEffect(cameraPermissionState.status) {
        when {
            cameraPermissionState.status.isGranted -> {
                viewModel.startCamera(context, lifecycleOwner)
            }
            cameraPermissionState.status.shouldShowRationale -> {
                // 권한 설명이 필요한 경우 (선택사항)
                // 예: Snackbar 또는 Dialog로 안내
            }
            else -> {
                cameraPermissionState.launchPermissionRequest()
            }
        }
    }*/


    LaunchedEffect(cameraPermissionState.status) {
        if (cameraPermissionState.status.isGranted) {
            viewModel.startCamera(context, lifecycleOwner)
        } else if (!cameraPermissionState.status.shouldShowRationale) {
            cameraPermissionState.launchPermissionRequest()
        }
    }



}
