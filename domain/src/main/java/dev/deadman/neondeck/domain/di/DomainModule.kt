package dev.deadman.neondeck.domain.di

import dev.deadman.neondeck.domain.usecase.AddSoundUseCase
import dev.deadman.neondeck.domain.usecase.DeleteSoundUseCase
import dev.deadman.neondeck.domain.usecase.GetSoundsUseCase
import dev.deadman.neondeck.domain.usecase.ToggleSoundPlayUseCase
import dev.deadman.neondeck.domain.usecase.TrimAudioUseCase
import dev.deadman.neondeck.domain.usecase.UpdateSoundUseCase
import org.koin.dsl.module

val domainModule = module {
    factory { GetSoundsUseCase(get(), get()) }
    factory { ToggleSoundPlayUseCase(get()) }
    factory { AddSoundUseCase(get()) }
    factory { DeleteSoundUseCase(get()) }
    factory { TrimAudioUseCase(get()) }
    factory { UpdateSoundUseCase(get()) }
}
