package br.com.minhasfinancas.data.di

import android.content.Context
import androidx.room.Room
import br.com.minhasfinancas.data.db.AppDatabase
import br.com.minhasfinancas.data.db.AppMetadataDao
import br.com.minhasfinancas.data.db.MIGRATION_1_2
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME)
            .addMigrations(MIGRATION_1_2)
            .build()

    @Provides
    fun provideAppMetadataDao(database: AppDatabase): AppMetadataDao = database.appMetadataDao()
}
