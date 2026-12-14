package com.devpaul.auth.ui.login

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

internal suspend fun googleIdToken(context: Context, webClientId: String): String {
    require(webClientId.isNotBlank())
    val activityContext = generateSequence(context) { (it as? ContextWrapper)?.baseContext }
        .filterIsInstance<Activity>().firstOrNull() ?: context
    val option = GetSignInWithGoogleOption.Builder(webClientId).build()
    val result = CredentialManager.create(context).getCredential(
        context = activityContext,
        request = GetCredentialRequest.Builder().addCredentialOption(option).build(),
    )
    val credential = result.credential
    check(credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
    return GoogleIdTokenCredential.createFrom(credential.data).idToken
}
