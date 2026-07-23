package com.rezzalab.demodata.security

import java.security.MessageDigest

object PasswordHasher {
    fun hash(value: String): ByteArray =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray())

    fun constantTimeEquals(first: ByteArray, second: ByteArray): Boolean =
        MessageDigest.isEqual(first, second)
}
