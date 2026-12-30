package com.landeverett.copilot888

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class ProvablyFairResult(
    val roll: Double,
    val serverSeedSha256: String,
    val hmacSha512: String,
    val acceptedChunk: String,
    val acceptedChunkValue: Int
)

object ProvablyFairMath {
    /**
     * Port of nepster-web/gambling-tech RngTillHundred.
     * HMAC-SHA512(serverSeed, "${clientSeed}-${nonce}"), then scan
     * five-hex-character chunks until one is below 1,000,000.
     */
    fun calculate(serverSeed: String, clientSeed: String, nonce: Long): ProvablyFairResult? {
        if (serverSeed.isEmpty() || clientSeed.isEmpty() || nonce < 0L) return null
        val message = "${clientSeed}-${nonce}".toByteArray(StandardCharsets.UTF_8)
        val key = serverSeed.toByteArray(StandardCharsets.UTF_8)
        val mac = Mac.getInstance("HmacSHA512")
        mac.init(SecretKeySpec(key, "HmacSHA512"))
        val digest = mac.doFinal(message)
        val hex = digest.joinToString("") { "%02x".format(it.toInt() and 0xff) }
        var offset = 0
        while (offset + 5 <= hex.length) {
            val chunk = hex.substring(offset, offset + 5)
            val value = chunk.toInt(16)
            if (value < 1_000_000) {
                val sha = MessageDigest.getInstance("SHA-256")
                    .digest(key)
                    .joinToString("") { "%02x".format(it.toInt() and 0xff) }
                return ProvablyFairResult(
                    roll = (value % 10_000) / 100.0,
                    serverSeedSha256 = sha,
                    hmacSha512 = hex,
                    acceptedChunk = chunk,
                    acceptedChunkValue = value
                )
            }
            offset += 5
        }
        return null
    }

    fun verifyCommitment(serverSeed: String, publishedServerSeedHash: String): Boolean {
        if (serverSeed.isEmpty() || publishedServerSeedHash.isBlank()) return false
        val actual = MessageDigest.getInstance("SHA-256")
            .digest(serverSeed.toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
        return MessageDigest.isEqual(
            actual.lowercase().toByteArray(StandardCharsets.US_ASCII),
            publishedServerSeedHash.trim().lowercase().toByteArray(StandardCharsets.US_ASCII)
        )
    }
}
