package com.devpaul.profile.domain.usecase

import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppText
import com.devpaul.profile.domain.repository.ProfileRepository
import org.koin.core.annotation.Factory

@Factory
class UpdateAccountUC(private val repository: ProfileRepository) {
    suspend operator fun invoke(name: String, email: String): Boolean {
        val cleanName = name.trim()
        require(cleanName.length in 2..80) { AppText.get(UiTextR.string.ui_your_name_must_contain_between_2_and_c1d20) }
        val cleanEmail = email.trim()
        require(cleanEmail.length <= 254 && cleanEmail.matches(Regex("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))) {
            AppText.get(UiTextR.string.ui_enter_a_valid_email_address_e3c97)
        }
        return repository.updateAccount(cleanName, cleanEmail)
    }
}
