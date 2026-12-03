package com.Xehnopo2.Ponzuw.data.repository

import com.Xehnopo2.Ponzuw.data.local.PreferencesStore
import com.Xehnopo2.Ponzuw.domain.model.AppSettings
import com.Xehnopo2.Ponzuw.domain.repository.SettingsRepository

private const val KEY_CLOCKWISE = "opt_clockwise"
private const val KEY_HINTS = "opt_hints"
private const val KEY_REDUCED = "opt_reduced_motion"
private const val KEY_CONFIRM = "opt_confirm"

class SettingsRepositoryImpl(private val store: PreferencesStore) : SettingsRepository {

    override fun load(): AppSettings = AppSettings(
        clockwise = store.bool(KEY_CLOCKWISE, true),
        hintMarkers = store.bool(KEY_HINTS, true),
        reducedMotion = store.bool(KEY_REDUCED, false),
        confirmActions = store.bool(KEY_CONFIRM, false)
    )

    override fun save(settings: AppSettings) {
        store.putBool(KEY_CLOCKWISE, settings.clockwise)
        store.putBool(KEY_HINTS, settings.hintMarkers)
        store.putBool(KEY_REDUCED, settings.reducedMotion)
        store.putBool(KEY_CONFIRM, settings.confirmActions)
    }
}
