package com.devpaul.auth.data.datasource.remote

import com.devpaul.auth.data.datasource.mapper.toDomain
import com.devpaul.auth.domain.entity.Auth
import com.devpaul.auth.domain.entity.Register
import com.devpaul.core_data.util.Constant
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.withTimeout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import org.koin.core.annotation.Factory

@Factory
class FirebaseAuthDS(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) {

    suspend fun signInWithGoogle(idToken: String): Auth {
        val user = auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
            .await().user ?: error("Firebase user is null")
        try {
            withTimeout(15_000) {
                val document = firestore.collection(Constant.USERS_COLLECTION).document(user.uid)
                firestore.runTransaction { transaction ->
                    if (!transaction.get(document).exists()) {
                        transaction.set(document, mapOf(
                            "uid" to user.uid,
                            "name" to user.displayName.orEmpty(),
                            "lastname" to "",
                            "email" to user.email.orEmpty(),
                            "phone" to "",
                            "birthdate" to "",
                            "image" to user.photoUrl?.toString().orEmpty(),
                        ))
                    }
                }.await()
            }
        } catch (error: Exception) {
            auth.signOut()
            throw error
        }
        return user.toDomain()
    }

    fun hasActiveSession(): Boolean = auth.currentUser != null

    suspend fun login(
        email: String,
        password: String,
    ): Auth {
        val result = auth
            .signInWithEmailAndPassword(email, password)
            .await()

        val user = result.user
            ?: throw IllegalStateException("Firebase user is null")

        return user.toDomain()
    }

    suspend fun register(
        name: String,
        lastname: String,
        email: String,
        password: String,
    ): Register {
        val result = auth
            .createUserWithEmailAndPassword(email, password)
            .await()

        val user = result.user
            ?: throw IllegalStateException("Firebase user is null")

        val uid = user.uid

        try {
            firestore.collection(Constant.USERS_COLLECTION)
                .document(uid)
                .set(
                    mapOf(
                        "uid" to uid,
                        "name" to name,
                        "lastname" to lastname,
                        "email" to email,
                        "phone" to "",
                        "birthdate" to "",
                        "image" to ""
                    )
                )
                .await()
        } catch (ex: Exception) {
            user.delete().await()
            throw ex
        }

        return Register(
            status = 200,
            message = "Registration successful",
            uid = uid,
        )
    }

    suspend fun recoverPassword(email: String) {
        auth.sendPasswordResetEmail(email).await()
    }

}
