package com.devpaul.profile.ui.profile.components


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppText

@Composable
internal fun FeedbackDialog(
    saving: Boolean,
    sent: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit,
) {
    var rating by rememberSaveable { mutableStateOf(0) }
    var comment by rememberSaveable { mutableStateOf("") }
    Dialog(onDismissRequest = { if (!saving) onDismiss() }) {
        Surface(
            modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Icon(Icons.Outlined.StarBorder, contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(12.dp).size(24.dp))
                }
                Text(if (sent) AppText.get(UiTextR.string.ui_thank_you_for_your_feedback_2e890) else AppText.get(UiTextR.string.ui_suggestions_and_feedback_eb142),
                    style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                if (sent) {
                    Text(AppText.get(UiTextR.string.ui_your_rating_was_saved_successfully_b04f5), textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(AppText.get(UiTextR.string.ui_done_91acd)) }
                } else {
                    Text(AppText.get(UiTextR.string.ui_how_has_your_experience_with_infoperu_been_12021), textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth().selectableGroup()) {
                        for (star in 1..5) {
                            Box(
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                    .selectable(selected = rating == star, enabled = !saving, role = Role.RadioButton,
                                        onClick = { rating = star }),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(if (star <= rating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = AppText.get(UiTextR.string.ui_1_s_out_of_5_stars_9758c, star),
                                    tint = if (star <= rating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { if (it.length <= 1000) comment = it },
                        enabled = !saving,
                        label = { Text(AppText.get(UiTextR.string.ui_comment_optional_88494)) },
                        supportingText = { Text(AppText.get(UiTextR.string.ui_1_s_1000_you_can_update_your_561a0, comment.length)) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                    )
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center) }
                    Column {
                        Button(
                            onClick = { onSubmit(rating, comment) },
                            enabled = rating in 1..5 && !saving,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            if (saving) CircularProgressIndicator(modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            else Text(AppText.get(UiTextR.string.ui_send_rating_b469a))
                        }
                        TextButton(onClick = onDismiss, enabled = !saving,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(AppText.get(UiTextR.string.ui_cancel_c111e)) }
                    }
                }
            }
        }
    }
}
