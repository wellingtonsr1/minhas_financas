package br.com.minhasfinancas.data.di

import br.com.minhasfinancas.data.db.AppDatabase
import br.com.minhasfinancas.data.db.PlanningDao
import br.com.minhasfinancas.data.repository.PlanningRepositoryImpl
import br.com.minhasfinancas.domain.repository.PlanningRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PlanningModule {

    @Binds
    @Singleton
    abstract fun bindPlanningRepository(impl: PlanningRepositoryImpl): PlanningRepository

    companion object {
        @Provides
        fun providePlanningDao(database: AppDatabase): PlanningDao = database.planningDao()
    }
}
