package com.devpaul.shared.domain

import com.devpaul.core_domain.entity.Defaults
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.localization.AppText

fun handleDefaultErrors(
    error: Defaults<Nothing>,
    showSnackBar: (String) -> Unit
) {
    when (error) {
        is Defaults.InactiveNetworkError -> showSnackBar(AppText.get(UiTextR.string.ui_no_internet_connection_a6949))
        is Defaults.TimeoutError -> showSnackBar(AppText.get(UiTextR.string.ui_request_timed_out_d3836))
        is Defaults.ServerError -> showSnackBar(AppText.get(UiTextR.string.ui_server_error_9c31e))
        is Defaults.UnknownError -> showSnackBar(AppText.get(UiTextR.string.ui_unknown_error_9c256))
        is Defaults.CustomError -> showSnackBar(AppText.get(UiTextR.string.ui_unexpected_error_bc585))
        is Defaults.HttpError<*> -> showSnackBar("Error HTTP: ${error.code}")
    }
}
