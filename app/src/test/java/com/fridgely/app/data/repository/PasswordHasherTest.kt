package com.fridgely.app.data.repository

import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {
    @Test
    fun usesUniqueSaltsAndVerifiesOnlyTheMatchingPassword() {
        val first = PasswordHasher.hash("Fridge123")
        val second = PasswordHasher.hash("Fridge123")

        assertNotEquals(first.salt, second.salt)
        assertTrue(PasswordHasher.verifies("Fridge123", first))
        assertFalse(PasswordHasher.verifies("Wrong123", first))
    }
}