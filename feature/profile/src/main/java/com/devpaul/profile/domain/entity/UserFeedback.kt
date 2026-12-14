package com.devpaul.profile.domain.entity

import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppText

data class UserFeedback(val rating: Int, val comment: String) {
    init {
        require(rating in 1..5) { AppText.get(UiTextR.string.ui_select_1_to_5_stars_b5624) }
        require(comment.length <= 1000) { AppText.get(UiTextR.string.ui_comments_can_contain_up_to_1000_characters_4161d) }
    }
}
