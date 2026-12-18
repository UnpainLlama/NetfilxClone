package com.netflix.clone.di

import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.netflix.clone.data.local.database.NetflixDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule =
    module {
        single<NetflixDatabase> {
            Room
                .databaseBuilder(
                    context = androidContext(),
                    klass = NetflixDatabase::class.java,
                    name = "netflix-database",
                ).addMigrations(MIGRATION_1_2).build()
        }
    }


private val MIGRATION_1_2 =
    object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("ALTER TABLE movie_details ADD COLUMN voteAverage REAL")
            database.execSQL("ALTER TABLE series_details ADD COLUMN voteAverage REAL")
            database.execSQL("ALTER TABLE series_details ADD COLUMN episodeRuntime INTEGER")
            database.execSQL("ALTER TABLE series_details ADD COLUMN posterPath TEXT")
        }
    }
