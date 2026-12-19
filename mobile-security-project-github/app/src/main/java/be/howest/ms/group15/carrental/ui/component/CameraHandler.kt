package be.howest.ms.group15.carrental.ui.component

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import be.howest.ms.group15.carrental.security.SecurePhotoStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

object CameraHandler {

    private fun createTempPhotoFile(context: Context): File {
        val directory = File(
            context.cacheDir,
            "camera_capture"
        )

        if (!directory.isDirectory && !directory.mkdirs()) {
            throw IOException("Cannot create camera directory")
        }

        return File.createTempFile(
            "capture_",
            ".jpg",
            directory
        )
    }

    private fun getPhotoUri(context: Context, photoFile: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
    }

    fun prepareFiles(context: Context): Pair<File, Uri> {
        val photoFile = createTempPhotoFile(context)
        val photoUri = getPhotoUri(context, photoFile)
        return Pair(photoFile, photoUri)
    }

    suspend fun processAndEncryptPhoto(context: Context, photoFile: File): Bitmap {
        return withContext(Dispatchers.IO) {
            val encryptedFile = SecurePhotoStorage.encryptPhoto(
                context.applicationContext,
                photoFile
            )
            SecurePhotoStorage.decryptPhoto(encryptedFile)
        }
    }

    suspend fun onSuccessfulCapture(
        context: Context,
        photoFile: File,
        onPhotoStored: suspend (bitmap: Bitmap) -> Unit
    ): Bitmap {
        try {
            // Encrypt and decrypt the captured photograph for preview.
            val bitmap = processAndEncryptPhoto(context, photoFile)

            try {
                withContext(Dispatchers.IO) {
                    onPhotoStored(bitmap)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Log.w("Car Rental","Photo saved, but demo card insertion failed: ${e.message}")
                    Toast.makeText(
                        context,
                        "Photo saved, but demo card insertion failed: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            return bitmap

        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    "Failed to process photo securely",
                    Toast.LENGTH_LONG
                ).show()
            }
            throw e

        } finally {
            // Ensure plaintext cleanup is attempted even if processing was canceled.
            withContext(NonCancellable + Dispatchers.IO) {
                photoFile.delete()
            }
        }
    }
}
