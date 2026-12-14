package com.devpaul.profile.domain.usecase

import com.devpaul.profile.domain.repository.ProfileRepository
import java.lang.reflect.Proxy
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class UpdateAccountTest {
    @Test
    fun trimsAccountFieldsAndReportsPendingVerification() = runBlocking {
        var receivedName = ""
        var receivedEmail = ""
        val repository = repository { name, email ->
            receivedName = name
            receivedEmail = email
            true
        }
        assertTrue(UpdateAccountUC(repository)("  Paul  ", "  paul@example.com  "))
        assertEquals("Paul", receivedName)
        assertEquals("paul@example.com", receivedEmail)
    }

    @Test
    fun rejectsInvalidFieldsBeforeWritingAccountData() = runBlocking {
        val repository = repository { _, _ -> error("Invalid input reached the repository") }
        for ((name, email) in listOf(
            " " to "paul@example.com",
            "a".repeat(81) to "paul@example.com",
            "Paul" to "invalid",
            "Paul" to "paul @example.com",
        )) {
            try {
                UpdateAccountUC(repository)(name, email)
                fail("Expected invalid fields to be rejected")
            } catch (_: IllegalArgumentException) {
                // No account write is allowed with invalid form data.
            }
        }
    }

    private fun repository(update: (String, String) -> Boolean): ProfileRepository =
        Proxy.newProxyInstance(
            ProfileRepository::class.java.classLoader,
            arrayOf(ProfileRepository::class.java),
        ) { _, method, args ->
            check(method.name == "updateAccount")
            update(args[0] as String, args[1] as String)
        } as ProfileRepository
}
