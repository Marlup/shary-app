package com.shary.app.core.domain.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PassphrasePolicyTest {

    @Test
    fun acceptsLongUncommonPassphrase() {
        val result = PassphrasePolicy.evaluate("correct horse battery staple 42")

        assertTrue(result.isValid)
        assertNull(result.message)
    }

    @Test
    fun rejectsShortPassphrase() {
        val result = PassphrasePolicy.evaluate("short-pass")

        assertFalse(result.isValid)
        assertNotNull(result.message)
    }

    @Test
    fun rejectsCommonPassphrase() {
        val result = PassphrasePolicy.evaluate("password1234")

        assertFalse(result.isValid)
        assertTrue(result.message.orEmpty().contains("common", ignoreCase = true))
    }

    @Test
    fun rejectsLowVarietyPassphrase() {
        val result = PassphrasePolicy.evaluate("aaaaaaaaaaaa")

        assertFalse(result.isValid)
        assertTrue(result.message.orEmpty().contains("variety", ignoreCase = true))
    }

    @Test
    fun allowsLongPassphraseWithSpaces() {
        val result = PassphrasePolicy.evaluate("a long passphrase with spaces")

        assertTrue(result.isValid)
    }
}
