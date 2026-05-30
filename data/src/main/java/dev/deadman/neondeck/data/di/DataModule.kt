package dev.deadman.neondeck.data.di

import androidx.room.Room
import dev.deadman.neondeck.data.local.SoundDatabase
import dev.deadman.neondeck.data.repository.SoundRepositoryImpl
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
}
