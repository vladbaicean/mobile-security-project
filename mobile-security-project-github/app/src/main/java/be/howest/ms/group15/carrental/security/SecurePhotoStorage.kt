package be.howest.ms.group15.carrental.security

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.DataInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.CipherOutputStream
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object SecurePhotoStorage {

    private const val KEY_ALIAS = "car_rental_photo_key"
    private const val KEYSTORE = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_SIZE = 12
    private const val TAG_BITS = 128
    private const val MAX_FILE_SIZE = 30L * 1024 * 1024

    private val MAGIC = "CRP1".toByteArray(Charsets.US_ASCII)

    // Retrieve the existing key or generate a new AES-256 key.
    @Synchronized
    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply {
            load(null)
        }

        val existingKey = keyStore.getKey(KEY_ALIAS, null)
        if (existingKey is SecretKey) return existingKey

        val keySpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT
        )
            .setKeySize(256)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(
                KeyProperties.ENCRYPTION_PADDING_NONE
            )
            .setRandomizedEncryptionRequired(true)
            .build()

        return KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            KEYSTORE
        ).apply {
            init(keySpec)
        }.generateKey()
    }

    private fun getExistingKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply {
            load(null)
        }

        return keyStore.getKey(KEY_ALIAS, null) as? SecretKey
            ?: throw IOException("Encryption key not found")
    }

    // Encrypt a JPEG and save the encrypted file privately.
    fun encryptPhoto(context: Context, photoFile: File): File {
        val directory = File(
            context.noBackupFilesDir,
            "secure_photos"
        )

        if (!directory.isDirectory && !directory.mkdirs()) {
            throw IOException("Cannot create photo directory")
        }

        val encryptedFile = File(
            directory,
            "photo_${UUID.randomUUID()}.enc"
        )

        try {
            if (!photoFile.isFile ||
                photoFile.length() == 0L ||
                photoFile.length() > MAX_FILE_SIZE
            ) {
                throw IOException("Invalid photo file")
            }

            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.ENCRYPT_MODE,
                getOrCreateKey()
            )

            val iv = cipher.iv
            if (iv.size != IV_SIZE) {
                throw IOException("Unexpected IV length")
            }

            FileOutputStream(encryptedFile).use { output ->
                // Store format marker and encryption IV.
                output.write(MAGIC)
                output.write(iv)

                // Encrypt JPEG data while copying.
                CipherOutputStream(output, cipher).use { encrypted ->
                    photoFile.inputStream().use { input ->
                        input.copyTo(encrypted)
                    }
                }
            }

            // Never treat storage as successful if plaintext remains.
            if (!photoFile.delete()) {
                throw IOException("Failed to delete original photo")
            }

            return encryptedFile

        } catch (e: Exception) {
            encryptedFile.delete()
            throw e

        } finally {
            // Best-effort cleanup after any failure.
            if (photoFile.exists()) {
                photoFile.delete()
            }
        }
    }

    // Decrypt an encrypted photograph into a Bitmap.
    fun decryptPhoto(encryptedFile: File): Bitmap {
        if (!encryptedFile.isFile ||
            encryptedFile.length() < MAGIC.size + IV_SIZE + 16L ||
            encryptedFile.length() > MAX_FILE_SIZE + 1024L
        ) {
            throw IOException("Invalid encrypted photo")
        }

        val plaintext = DataInputStream(
            FileInputStream(encryptedFile)
        ).use { input ->

            val header = ByteArray(MAGIC.size)
            input.readFully(header)

            if (!header.contentEquals(MAGIC)) {
                throw IOException("Unknown photo format")
            }

            val iv = ByteArray(IV_SIZE)
            input.readFully(iv)

            val ciphertext = input.readBytes()

            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                getExistingKey(),
                GCMParameterSpec(TAG_BITS, iv)
            )

            // AES-GCM also verifies the encrypted data's integrity.
            cipher.doFinal(ciphertext)
        }

        try {
            val bounds = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }

            BitmapFactory.decodeByteArray(
                plaintext,
                0,
                plaintext.size,
                bounds
            )

            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                throw IOException("Invalid JPEG image")
            }

            var sampleSize = 1

            while (
                bounds.outWidth / sampleSize > 1600 ||
                bounds.outHeight / sampleSize > 1600
            ) {
                sampleSize *= 2
            }

            val options = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }

            return BitmapFactory.decodeByteArray(
                plaintext,
                0,
                plaintext.size,
                options
            ) ?: throw IOException("Cannot decode photograph")

        } finally {
            plaintext.fill(0)
        }
    }
}