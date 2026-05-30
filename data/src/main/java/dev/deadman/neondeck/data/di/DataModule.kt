package dev.deadman.neondeck.data.di

import androidx.room.Room
import dev.deadman.neondeck.data.audio.AudioPlayerImpl
import dev.deadman.neondeck.data.audio.AudioTrimmerImpl
import dev.deadman.neondeck.data.local.SoundDatabase
import dev.deadman.neondeck.data.repository.SoundRepositoryImpl
import dev.deadman.neondeck.domain.repository.AudioPlayer
import dev.deadman.neondeck.domain.repository.AudioTrimmer
import dev.deadman.neondeck.domain.repository.SoundRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            SoundDatabase::class.java,
            "neondeck_database"
        ).build()
    }

    single { get<SoundDatabase>().soundDao }

    single<SoundRepository> { SoundRepositoryImpl(get()) }

    single<AudioPlayer> { AudioPlayerImpl(androidContext()) }

    single<AudioTrimmer> { AudioTrimmerImpl() }
}
