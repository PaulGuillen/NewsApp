package com.devpaul.auth.domain.usecase

import com.devpaul.auth.domain.entity.Auth
import com.devpaul.auth.domain.entity.Register
import com.devpaul.auth.domain.repository.AuthRepository
import com.devpaul.core_domain.entity.Output
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class GoogleSignInTest {
    @Test
    fun returnsAuthenticatedUserOnlyAfterRepositoryCompletes() = runBlocking {
        val user = Auth(uid = "user-1", email = "test@example.com", name = "Test")
        var receivedToken = ""
        val repository = FakeRepository { token -> receivedToken = token; user }
        val result = AuthUC(repository).signInWithGoogle("synthetic-token")
        assertTrue(result is Output.Success)
        assertEquals(user, (result as Output.Success).data)
        assertEquals("synthetic-token", receivedToken)
    }

    @Test
    fun profileFailureDoesNotBecomeSuccessfulLogin() = runBlocking {
        val error = IllegalStateException("Profile unavailable")
        val result = AuthUC(FakeRepository { throw error }).signInWithGoogle("synthetic-token")
        assertTrue(result is Output.Failure)
        assertSame(error, ((result as Output.Failure).error as AuthUC.Failure.Unknown).throwable)
    }

    @Test
    fun cancellationPropagatesWithoutBecomingAuthFailure() = runBlocking {
        val cancellation = CancellationException("cancelled")
        try {
            AuthUC(FakeRepository { throw cancellation }).signInWithGoogle("synthetic-token")
            fail("Expected cancellation")
        } catch (actual: CancellationException) {
            assertSame(cancellation, actual)
        }
    }

    private class FakeRepository(private val google: suspend (String) -> Auth) : AuthRepository {
        override suspend fun signInWithGoogle(idToken: String): Auth = google(idToken)
        override fun hasActiveSession(): Boolean = false
        override suspend fun login(email: String, password: String): Auth = error("Unused")
        override suspend fun register(name: String, lastname: String, email: String, password: String): Register = error("Unused")
        override suspend fun recoverPassword(email: String) = Unit
    }
}
