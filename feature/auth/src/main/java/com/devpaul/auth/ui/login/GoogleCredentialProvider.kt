package com.devpaul.auth.ui.login

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

internal suspend fun googleIdToken(context: Context, webClientId: String): String {
    require(webClientId.isNotBlank())
    val option = GetSignInWithGoogleOption.Builder(webClientId).build()
    val result = CredentialManager.create(context).getCredential(
        context = context,
        request = GetCredentialRequest.Builder().addCredentialOption(option).build(),
    )
    val credential = result.credential
    check(credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
    return GoogleIdTokenCredential.createFrom(credential.data).idToken
}
