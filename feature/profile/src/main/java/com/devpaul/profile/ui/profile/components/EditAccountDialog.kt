package com.devpaul.profile.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppText

@Composable
internal fun EditAccountDialog(
    name: String,
    email: String,
    saving: Boolean,
    error: String?,
    notice: String?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var editedName by rememberSaveable { mutableStateOf(name) }
    var editedEmail by rememberSaveable { mutableStateOf(email) }
    val changed = editedName.trim() != name || editedEmail.trim() != email
    Dialog(onDismissRequest = { if (!saving) onDismiss() }) {
        Surface(
            modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(if (notice == null) AppText.get(UiTextR.string.ui_edit_profile_673d7) else AppText.get(UiTextR.string.ui_verify_your_email_aff6c),
                    style = MaterialTheme.typography.titleLarge)
                if (notice != null) {
                    Text(notice, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(AppText.get(UiTextR.string.ui_got_it_ee24e)) }
                } else {
                    Text(AppText.get(UiTextR.string.ui_update_your_name_and_account_email_if_b04c3),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { if (it.length <= 80) editedName = it },
                        label = { Text(AppText.get(UiTextR.string.register_screen_name)) },
                        leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                        enabled = !saving,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = editedEmail,
                        onValueChange = { if (it.length <= 254) editedEmail = it },
                        label = { Text(AppText.get(UiTextR.string.ui_account_email_dd4af)) },
                        leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                        enabled = !saving,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall) }
                    Button(
                        onClick = { onSave(editedName.trim(), editedEmail.trim()) },
                        enabled = !saving && changed && editedName.trim().length >= 2 && editedEmail.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        if (saving) CircularProgressIndicator(modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        else Text(AppText.get(UiTextR.string.ui_save_changes_831d4))
                    }
                    TextButton(onClick = onDismiss, enabled = !saving,
                        modifier = Modifier.fillMaxWidth()) { Text(AppText.get(UiTextR.string.ui_cancel_c111e)) }
                }
            }
        }
    }
}
