package com.devpaul.shared.ui.legal

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.devpaul.core_data.util.Constant
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppText
import com.devpaul.shared.BuildConfig
import com.devpaul.shared.ui.components.molecules.TopBarPrincipal
import com.devpaul.shared.ui.components.organisms.BaseContentLayout

enum class LegalDocument(private val titleResource: Int) {
    Terms(UiTextR.string.ui_terms_and_conditions_5878e),
    Privacy(UiTextR.string.ui_privacy_policy_fe7a4);

    val title: String get() = AppText.get(titleResource)
}

private data class LegalSection(val title: String, val body: String)

@Composable
fun LegalDocumentScreen(document: LegalDocument, onBack: () -> Unit) {
    val context = LocalContext.current
    BaseContentLayout(
        header = {
            TopBarPrincipal(style = 2, title = document.title, onStartIconClick = onBack)
        },
        body = {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text("InfoPerú", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(AppText.get(UiTextR.string.ui_effective_november_1_2026_document_version_1_4d9bf, Constant.LEGAL_DOCUMENT_VERSION),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                document.sections().forEach { section ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(section.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(section.body, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(AppText.get(UiTextR.string.ui_contact_and_requests_ecec8), style = MaterialTheme.typography.titleMedium)
                        Text(BuildConfig.LEGAL_RESPONSIBLE, style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = {
                            val email = BuildConfig.LEGAL_CONTACT_EMAIL
                            val intent = if (email.isNotBlank()) {
                                Intent(Intent.ACTION_SENDTO, "mailto:$email".toUri())
                            } else {
                                Intent(Intent.ACTION_VIEW,
                                    "https://play.google.com/store/apps/details?id=com.devpaul.infographic".toUri())
                            }
                            try {
                                context.startActivity(intent)
                            } catch (_: ActivityNotFoundException) {
                                Toast.makeText(context, AppText.get(UiTextR.string.ui_no_app_is_available_to_open_this_3bb6a), Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Text(BuildConfig.LEGAL_CONTACT_EMAIL.ifBlank { AppText.get(UiTextR.string.ui_developer_contact_on_google_play_fb7f5) })
                        }
                    }
                }
            }
        }
    )
}

private fun LegalDocument.sections(): List<LegalSection> = when (this) {
    LegalDocument.Terms -> listOf(
        LegalSection(AppText.get(UiTextR.string.ui_1_service_and_operator_d7192),
            AppText.get(UiTextR.string.ui_infoperu_is_an_information_app_managed_by_636c2, BuildConfig.LEGAL_RESPONSIBLE)),
        LegalSection(AppText.get(UiTextR.string.ui_2_use_of_information_9a395),
            AppText.get(UiTextR.string.ui_news_and_data_come_from_external_sources_d6992)),
        LegalSection(AppText.get(UiTextR.string.ui_3_account_and_security_b7b26),
            AppText.get(UiTextR.string.ui_provide_information_you_may_lawfully_use_and_dd246)),
        LegalSection(AppText.get(UiTextR.string.ui_4_suggestions_and_feedback_442e1),
            AppText.get(UiTextR.string.ui_from_profile_you_can_submit_a_rating_0617c)),
        LegalSection(AppText.get(UiTextR.string.ui_5_respectful_participation_ccc47),
            AppText.get(UiTextR.string.ui_share_ideas_related_to_infoperu_do_not_bdf22)),
        LegalSection(AppText.get(UiTextR.string.ui_6_content_and_external_links_59f57),
            AppText.get(UiTextR.string.ui_rights_to_news_images_brands_and_publications_e1ce9)),
        LegalSection(AppText.get(UiTextR.string.ui_7_availability_and_changes_cb2ca),
            AppText.get(UiTextR.string.ui_the_service_may_be_interrupted_for_maintenance_0f23b)),
        LegalSection(AppText.get(UiTextR.string.ui_8_privacy_and_questions_48d43),
            AppText.get(UiTextR.string.ui_the_privacy_policy_describes_the_data_processed_79f8e))
    )
    LegalDocument.Privacy -> listOf(
        LegalSection(AppText.get(UiTextR.string.ui_1_controller_and_scope_413fb),
            AppText.get(UiTextR.string.ui_1_s_manages_infoperu_and_the_processing_d2ff4, BuildConfig.LEGAL_RESPONSIBLE)),
        LegalSection(AppText.get(UiTextR.string.ui_2_account_and_profile_data_cb4cc),
            AppText.get(UiTextR.string.ui_when_signing_up_you_provide_your_name_a16cc)),
        LegalSection(AppText.get(UiTextR.string.ui_3_photos_and_permissions_b0f56),
            AppText.get(UiTextR.string.ui_camera_access_is_requested_when_you_choose_51e68)),
        LegalSection(AppText.get(UiTextR.string.ui_4_participation_and_visible_data_ef4cf),
            AppText.get(UiTextR.string.ui_when_you_submit_a_suggestion_or_comment_735da)),
        LegalSection(AppText.get(UiTextR.string.ui_5_purposes_and_integrated_services_e2947),
            AppText.get(UiTextR.string.ui_data_is_used_to_create_and_recover_70345)),
        LegalSection(AppText.get(UiTextR.string.ui_6_providers_and_transfers_3398c),
            AppText.get(UiTextR.string.ui_data_is_processed_through_infrastructure_providers_including_65b6f)),
        LegalSection(AppText.get(UiTextR.string.ui_7_retention_and_protection_0cff5),
            AppText.get(UiTextR.string.ui_data_is_retained_as_needed_for_the_f6b75)),
        LegalSection(AppText.get(UiTextR.string.ui_8_your_rights_and_deletion_b20e8),
            AppText.get(UiTextR.string.ui_you_may_request_information_about_your_data_069a8)),
        LegalSection(AppText.get(UiTextR.string.ui_9_minors_and_updates_ed21a),
            AppText.get(UiTextR.string.ui_if_you_are_a_minor_use_the_1552b))
    )
}
