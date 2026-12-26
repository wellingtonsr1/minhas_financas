package br.com.minhasfinancas.data.di

import android.content.Context
import androidx.room.Room
import br.com.minhasfinancas.data.db.AppDatabase
import br.com.minhasfinancas.data.db.AppMetadataDao
import br.com.minhasfinancas.data.db.MIGRATION_1_2
import br.com.minhasfinancas.data.db.MIGRATION_2_3
import br.com.minhasfinancas.data.db.MIGRATION_3_4
import br.com.minhasfinancas.data.db.MIGRATION_4_5
import br.com.minhasfinancas.data.db.MIGRATION_5_6
import br.com.minhasfinancas.data.db.MIGRATION_6_7
import br.com.minhasfinancas.data.db.MIGRATION_7_8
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
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
            .build()

    @Provides
    fun provideAppMetadataDao(database: AppDatabase): AppMetadataDao = database.appMetadataDao()

    @Provides
    fun provideCategoryDao(database: AppDatabase): br.com.minhasfinancas.data.db.CategoryDao = database.categoryDao()

    @Provides
    fun provideTransactionDao(database: AppDatabase): br.com.minhasfinancas.data.db.TransactionDao = database.transactionDao()

    @Provides
    fun provideCardDao(database: AppDatabase): br.com.minhasfinancas.data.db.CardDao = database.cardDao()
}
