package be.howest.ms.group15.carrental.security

import android.util.Base64

/**
 * INSECURE Encryption
 *
 * Uses XOR with a hardcoded key.
 */
object WeakBankCardEncryption {

    private const val KEY = 0x5A

    fun encrypt(value: String): String {
        val bytes = value.toByteArray(Charsets.UTF_8)

        val encrypted = bytes.map { byte ->
            (byte.toInt() xor KEY).toByte()
        }.toByteArray()

        return Base64.encodeToString(
            encrypted,
            Base64.NO_WRAP
        )
    }

    fun decrypt(value: String): String {
        val encrypted = Base64.decode(
            value,
            Base64.NO_WRAP
        )

        val decrypted = encrypted.map { byte ->
            (byte.toInt() xor KEY).toByte()
        }.toByteArray()

        return String(decrypted, Charsets.UTF_8)
    }
}