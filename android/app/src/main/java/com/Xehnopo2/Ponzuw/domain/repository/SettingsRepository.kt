package com.Xehnopo2.Ponzuw.domain.repository

import com.Xehnopo2.Ponzuw.domain.model.AppSettings

interface SettingsRepository {
    fun load(): AppSettings
    fun save(settings: AppSettings)
}
