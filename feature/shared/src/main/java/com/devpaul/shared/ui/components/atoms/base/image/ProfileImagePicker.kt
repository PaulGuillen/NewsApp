package com.devpaul.shared.ui.components.atoms.base.image

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.devpaul.core_platform.R
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppText
import com.devpaul.core_platform.theme.BrickRed
import com.devpaul.shared.domain.uriToBase64
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProfileImagePicker(
    defaultImageUrl: String,
    base64Image: String?,
    modifier: Modifier = Modifier,
    showDialogOnClick: Boolean = true,
    isCircular: Boolean = false,
    onImageSelected: (base64: String?, uri: Uri?) -> Unit
) {
    val isInPreview = LocalInspectionMode.current

    if (isInPreview) {
        Box(
            modifier = modifier
                .size(240.dp)
                .clip(CircleShape)
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.baseline_sentiment_very_dissatisfied_24),
                contentDescription = "Preview User",
                tint = Color.DarkGray,
                modifier = Modifier.fillMaxSize().padding(8.dp)
            )
            CameraIconOverlay()
        }
        return
    }

    val context = LocalContext.current
    val imageUri = remember { mutableStateOf<Uri?>(null) }
    val showDialog = remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var imageProcessingJob by remember { mutableStateOf<Job?>(null) }
    val currentOnImageSelected by rememberUpdatedState(onImageSelected)

    fun selectImage(uri: Uri) {
        imageProcessingJob?.cancel()
        imageProcessingJob = coroutineScope.launch {
            val base64 = try {
                uriToBase64(context, uri)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                Toast.makeText(context, AppText.get(UiTextR.string.ui_could_not_process_the_image_6e39d), Toast.LENGTH_SHORT).show()
                return@launch
            }
            imageUri.value = uri
            currentOnImageSelected(base64, uri)
        }
    }

    val photoFile = remember {
        File(context.getExternalFilesDir("Pictures"), "profile_${System.currentTimeMillis()}.jpg")
    }
    val photoUri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        photoFile
    )

    val cameraLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                selectImage(photoUri)
            }
        }

    val galleryLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                selectImage(it)
            }
        }

    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                showDialog.value = false
                cameraLauncher.launch(photoUri)
            } else {
                Toast.makeText(context, AppText.get(UiTextR.string.ui_camera_permission_denied_34f56), Toast.LENGTH_SHORT).show()
            }
        }

    val imageBytes by produceState<ByteArray?>(initialValue = null, key1 = base64Image) {
        value = withContext(Dispatchers.Default) {
            try {
                base64Image?.let { Base64.decode(it, Base64.DEFAULT) }
            } catch (_: IllegalArgumentException) {
                null
            }
        }
    }

    if (showDialog.value) {
        AlertDialog(
            onDismissRequest = { showDialog.value = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            iconContentColor = MaterialTheme.colorScheme.primary,
            tonalElevation = 0.dp,
            title = { Text(AppText.get(UiTextR.string.ui_select_image_d3423), style = MaterialTheme.typography.titleMedium) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CameraOrGalleryOption(AppText.get(UiTextR.string.ui_camera_0c76e), R.drawable.outline_photo_camera_24) {
                        showDialog.value = false
                        if (ContextCompat.checkSelfPermission(
                                context, Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            cameraLauncher.launch(photoUri)
                        } else {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }

                    CameraOrGalleryOption(AppText.get(UiTextR.string.ui_gallery_b267d), R.drawable.outline_gallery_thumbnail_24) {
                        showDialog.value = false
                        galleryLauncher.launch("image/*")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {}
        )
    }

    Box(
        modifier = modifier
            .size(240.dp)
            .clickable(enabled = showDialogOnClick) { showDialog.value = true },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(if (isCircular) CircleShape else RectangleShape)
                .background(Color.White)
        ) {
            val imageModifier = Modifier
                .fillMaxSize()
                .clip(if (isCircular) CircleShape else RectangleShape)

            AsyncImage(
                model = imageBytes ?: imageUri.value ?: defaultImageUrl,
                contentDescription = AppText.get(UiTextR.string.ui_profile_photo_4eb8e),
                contentScale = ContentScale.Crop,
                modifier = imageModifier
            )
        }

        if (showDialogOnClick) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-12).dp, y = (-12).dp)
                    .size(42.dp)
                    .background(BrickRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.outline_photo_camera_24),
                    contentDescription = AppText.get(UiTextR.string.ui_change_photo_6ae0b),
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

}

@Composable
private fun CameraOrGalleryOption(label: String, iconId: Int, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Icon(
            painter = painterResource(id = iconId),
            contentDescription = label,
            modifier = Modifier.size(48.dp).padding(4.dp)
        )
        Text(label)
    }
}

@Composable
private fun BoxScope.CameraIconOverlay() {
    Box(
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .offset(x = (-12).dp, y = (-12).dp)
            .size(42.dp)
            .background(BrickRed, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.outline_photo_camera_24),
            contentDescription = AppText.get(UiTextR.string.ui_change_photo_6ae0b),
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}
