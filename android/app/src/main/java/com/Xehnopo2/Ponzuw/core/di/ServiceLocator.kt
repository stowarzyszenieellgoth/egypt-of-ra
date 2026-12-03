package com.Xehnopo2.Ponzuw.core.di

import android.content.Context
import com.Xehnopo2.Ponzuw.data.local.PreferencesStore
import com.Xehnopo2.Ponzuw.data.repository.ProgressRepositoryImpl
import com.Xehnopo2.Ponzuw.data.repository.SettingsRepositoryImpl
import com.Xehnopo2.Ponzuw.domain.repository.ProgressRepository
import com.Xehnopo2.Ponzuw.domain.repository.SettingsRepository
import com.Xehnopo2.Ponzuw.domain.usecase.ApplyShiftUseCase
import com.Xehnopo2.Ponzuw.domain.usecase.ComputeChargeUseCase
import com.Xehnopo2.Ponzuw.domain.usecase.GenerateStageUseCase
import com.Xehnopo2.Ponzuw.domain.usecase.ScoreStageUseCase
import com.Xehnopo2.Ponzuw.domain.usecase.UpdateMissionsUseCase

object ServiceLocator {

    private var store: PreferencesStore? = null
    private var progress: ProgressRepository? = null
    private var settings: SettingsRepository? = null

    val computeCharge = ComputeChargeUseCase()
    val generateStage = GenerateStageUseCase(computeCharge)
    val applyShift = ApplyShiftUseCase()
    val scoreStage = ScoreStageUseCase()

    fun init(context: Context) {
        if (store != null) return
        val created = PreferencesStore(context)
        store = created
        progress = ProgressRepositoryImpl(created, UpdateMissionsUseCase())
        settings = SettingsRepositoryImpl(created)
    }

    fun progressRepository(): ProgressRepository = requireNotNull(progress)

    fun settingsRepository(): SettingsRepository = requireNotNull(settings)

    val viewModelFactory: AppViewModelFactory by lazy { AppViewModelFactory() }
}
