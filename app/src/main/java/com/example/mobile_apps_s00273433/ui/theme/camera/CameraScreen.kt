package com.example.mobile_apps_s00273433.ui.theme.camera

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_apps_s00273433.util.newPhotoFile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    onDone: () -> Unit,
    viewModel: CameraViewModel = viewModel(factory =
        CameraViewModel.Factory),
) {
    val context = LocalContext.current
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    LaunchedEffect(saved) { if (saved) onDone() }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context,
                Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    var askedOnce by rememberSaveable { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasPermission && !askedOnce) {
            askedOnce = true
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Take photo") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.Filled.Close, contentDescription = "Close camera")
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (hasPermission) {
                CameraCapture(onPhotoSaved = viewModel::onPhotoSaved)
            } else {

                Column(
                    Modifier.fillMaxSize().padding(32.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp,
                        Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "DIY Log needs the camera to photograph your project. If the request doesn't appear, allow it in the system Settings app.",
                                textAlign = TextAlign.Center,
                    )
                    Button(onClick = {
                        permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                        Text("Allow camera")
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraCapture(onPhotoSaved: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isCapturing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val cameraController = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        }
    }
    DisposableEffect(lifecycleOwner) {
        cameraController.bindToLifecycle(lifecycleOwner)
        onDispose { cameraController.unbind() }
    }
    Box(Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->PreviewView(ctx).apply {
                controller = cameraController
                scaleType = PreviewView.ScaleType.FIT_CENTER
            }
            },
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            Modifier.align(Alignment.BottomCenter).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            error?.let { message ->
                Surface(color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium) {
                    Text(message, color =
                        MaterialTheme.colorScheme.onErrorContainer, modifier =
                        Modifier.padding(12.dp))
                }
            }
            Button(
                onClick = {
                    val file = newPhotoFile(context)
                    isCapturing = true
                    error = null
                    cameraController.takePicture(
                        ImageCapture.OutputFileOptions.Builder(file).build(),
                        ContextCompat.getMainExecutor(context),
                        object : ImageCapture.OnImageSavedCallback {
                            override fun onImageSaved(
                                output:
                                ImageCapture.OutputFileResults
                            ) {
                                onPhotoSaved(file.absolutePath)
                            }

                            override fun onError(
                                exception:
                                ImageCaptureException
                            ) {
                                "${ exception.message }"
                            }
                        },
                    )
                },
                enabled = !isCapturing,
                modifier = Modifier.height(56.dp).widthIn(min = 160.dp),
            ) {
                Text(if (isCapturing) "Saving…" else "Capture")
            }
        }
    }
}
