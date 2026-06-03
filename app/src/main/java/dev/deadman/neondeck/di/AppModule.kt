package dev.deadman.neondeck.di

import dev.deadman.neondeck.ui.record.RecordViewModel
import dev.deadman.neondeck.ui.settings.SettingsViewModel
import dev.deadman.neondeck.ui.soundboard.AddSoundViewModel
import dev.deadman.neondeck.ui.soundboard.SoundboardViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    viewModel { SoundboardViewModel(get(), get(), get(), get(), get(), get(), get()) }
    viewModel { AddSoundViewModel(get(), get(), get()) }
    viewModel { SettingsViewModel(get()) }
    viewModel { RecordViewModel(get(), get(), get(), get(), get(), androidContext().cacheDir, androidContext().filesDir) }
}
