package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EggRed
import com.example.ui.theme.EggRoyalBlue
import com.example.ui.theme.EggRoyalBlueDark
import com.example.ui.theme.EggRoyalBlueSoft
import com.example.util.ProductPhotoStorage
import com.example.util.rememberProductImageBitmap
import kotlinx.coroutines.launch

@Composable
fun EggPhotoPickerCard(
    imagePath: String,
    onImagePathChange: (String) -> Unit,
    isCopyingPhoto: Boolean,
    onCopyingPhotoChange: (Boolean) -> Unit,
    subtitle: String = "ক্যামেরা, গ্যালারি বা ফাইল থেকে ডিমের ছবি দিন",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var photoLoadError by remember { mutableStateOf(false) }
    var pendingCameraPath by rememberSaveable { mutableStateOf("") }

    fun handlePickedUri(uri: Uri?) {
        if (uri == null) return
        scope.launch {
            onCopyingPhotoChange(true)
            photoLoadError = false
            val savedPath = ProductPhotoStorage.copyPickedImageToInternal(context, uri)
            if (savedPath != null) {
                onImagePathChange(savedPath)
                photoLoadError = false
            } else {
                photoLoadError = true
                Toast.makeText(context, "ছবি পড়া যায়নি, অন্য ছবি চেষ্টা করুন", Toast.LENGTH_SHORT).show()
            }
            onCopyingPhotoChange(false)
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> handlePickedUri(uri) }

    val galleryPickLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            handlePickedUri(result.data?.data)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> handlePickedUri(uri) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val camPath = pendingCameraPath
        pendingCameraPath = ""
        if (success && camPath.isNotBlank()) {
            scope.launch {
                onCopyingPhotoChange(true)
                photoLoadError = false
                val savedPath = ProductPhotoStorage.copyCameraFileToInternal(context, camPath)
                if (savedPath != null) {
                    onImagePathChange(savedPath)
                    photoLoadError = false
                } else {
                    photoLoadError = true
                    Toast.makeText(context, "ক্যামেরার ছবি সেভ করা যায়নি", Toast.LENGTH_SHORT).show()
                }
                onCopyingPhotoChange(false)
            }
        }
    }

    // Opens Android Files / Downloads / Images browser directly (avoids empty Photo Picker sheet)
    fun openFilesAndMediaPicker() {
        val opened = runCatching {
            openDocumentLauncher.launch(arrayOf("image/*"))
        }.isSuccess || runCatching {
            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }.isSuccess

        if (!opened) {
            Toast.makeText(context, "মিডিয়া/ফাইল খোলা যায়নি", Toast.LENGTH_SHORT).show()
        }
    }

    // Opens Gallery (ACTION_PICK) or falls back to Files/Media (OpenDocument) if no Gallery app exists
    fun openGalleryApp() {
        val pickIntent = Intent(Intent.ACTION_PICK).apply {
            setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*")
        }
        val opened = runCatching {
            galleryPickLauncher.launch(pickIntent)
            true
        }.getOrDefault(false)

        if (!opened) {
            openFilesAndMediaPicker()
        }
    }

    fun openCameraCapture() {
        val target = ProductPhotoStorage.createCameraCaptureTarget(context)
        if (target == null) {
            Toast.makeText(context, "ক্যামেরা প্রস্তুত করা যায়নি", Toast.LENGTH_SHORT).show()
            return
        }
        pendingCameraPath = target.second
        val launched = runCatching {
            takePictureLauncher.launch(target.first)
        }.isSuccess
        if (!launched) {
            pendingCameraPath = ""
            Toast.makeText(context, "এই ডিভাইসে ক্যামেরা পাওয়া যায়নি, ফাইল থেকে ছবি দিন", Toast.LENGTH_SHORT).show()
            openFilesAndMediaPicker()
        }
    }

    val previewBitmap = rememberProductImageBitmap(imagePath)

    Surface(
        onClick = { openFilesAndMediaPicker() },
        shape = RoundedCornerShape(14.dp),
        color = EggRoyalBlueSoft.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, EggRoyalBlue.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("pick_egg_photo_button")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCopyingPhoto) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp,
                            color = EggRoyalBlue
                        )
                    } else if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap,
                            contentDescription = "নির্বাচিত ডিমের ছবি",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AddAPhoto,
                            contentDescription = "ছবি আপলোড",
                            tint = EggRoyalBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            isCopyingPhoto -> "ছবি সেভ হচ্ছে..."
                            previewBitmap != null -> "ডিমের ছবি সেট হয়েছে"
                            else -> "ডিমের ছবি আপলোড করুন"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = EggRoyalBlueDark
                    )
                    Text(
                        text = when {
                            photoLoadError -> "ছবি পড়া যায়নি, আবার চেষ্টা করুন"
                            previewBitmap != null -> "বদলাতে নিচের ক্যামেরা, গ্যালারি বা মিডিয়া বাটনে ট্যাপ করুন"
                            else -> subtitle
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (photoLoadError) EggRed else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (imagePath.isNotBlank() && !isCopyingPhoto) {
                    IconButton(onClick = {
                        onImagePathChange("")
                        photoLoadError = false
                    }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "ছবি সরান", tint = EggRed)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilledTonalButton(
                    onClick = { openCameraCapture() },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_camera_photo_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "ক্যামেরা",
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "ক্যামেরা",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                FilledTonalButton(
                    onClick = { openGalleryApp() },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_gallery_photo_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = "গ্যালারি",
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "গ্যালারি",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = { openFilesAndMediaPicker() },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_files_media_photo_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = "ফাইল ও মিডিয়া",
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "মিডিয়া/ফাইল",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
