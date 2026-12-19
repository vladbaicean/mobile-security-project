package be.howest.ms.group15.carrental.ui.component

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun SecurePhotoCameraButton(
    modifier: Modifier = Modifier,
    onPhotoStored: suspend (bitmap: Bitmap) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Path of the temporary photo while the camera is open.
    var pendingPhotoPath by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    // Decrypted photograph displayed in the preview dialog.
    var previewBitmap by remember {
        mutableStateOf<Bitmap?>(null)
    }

    // Indicates whether encryption and decryption are in progress.
    var isProcessing by remember {
        mutableStateOf(false)
    }

    // Launches the camera and receives the capture result.
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->

        val photoFile = pendingPhotoPath?.let { File(it) }
        pendingPhotoPath = null

        if (!success) {
            // The user canceled the camera.
            photoFile?.delete()

        } else if (photoFile == null || !photoFile.isFile) {
            Toast.makeText(
                context,
                "Photo was not saved",
                Toast.LENGTH_SHORT
            ).show()

        } else {
            // A photo was captured successfully.
            isProcessing = true
            scope.launch {
                try {
                    previewBitmap = CameraHandler.onSuccessfulCapture(
                        context = context,
                        photoFile = photoFile,
                        onPhotoStored = onPhotoStored
                    )
                } catch (_: Exception) {
                    // Processing error handled in helper
                } finally {
                    isProcessing = false
                }
            }
        }
    }

    // Camera icon shown in the Cart header.
    IconButton(
        modifier = modifier,
        enabled = !isProcessing && pendingPhotoPath == null,
        onClick = {
            var createdFile: File? = null

            try {
                val (photoFile, photoUri) = CameraHandler.prepareFiles(context)
                createdFile = photoFile

                pendingPhotoPath = photoFile.absolutePath
                previewBitmap = null

                cameraLauncher.launch(photoUri)

            } catch (e: Exception) {
                createdFile?.delete()
                pendingPhotoPath = null

                Toast.makeText(
                    context,
                    "Unable to open camera",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    ) {
        if (isProcessing) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                imageVector = Icons.Default.PhotoCamera,
                contentDescription = "Take a demo card photo"
            )
        }
    }

    // Preview the decrypted photograph in a Compose dialog.
    previewBitmap?.let { bitmap ->
        AlertDialog(
            onDismissRequest = {
                previewBitmap = null
            },
            title = {
                Text("Decrypted photo from storage")
            },
            text = {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Decrypted photo preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    contentScale = ContentScale.Fit
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        previewBitmap = null
                    }
                ) {
                    Text("Close")
                }
            }
        )
    }
}