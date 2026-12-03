package com.Xehnopo2.Ponzuw.presentation.settings

import com.Xehnopo2.Ponzuw.domain.model.AppSettings

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val confirmWipe: Boolean = false,
    val wiped: Boolean = false
)
