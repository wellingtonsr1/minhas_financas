package br.com.minhasfinancas.data.di

import br.com.minhasfinancas.data.db.AppDatabase
import br.com.minhasfinancas.data.db.BudgetDao
import br.com.minhasfinancas.data.db.CardDao
import br.com.minhasfinancas.data.db.CategoryDao
import br.com.minhasfinancas.data.db.LedgerEntryDao
import br.com.minhasfinancas.data.repository.BudgetRepositoryImpl
import br.com.minhasfinancas.domain.usecase.CreateBudget
import br.com.minhasfinancas.domain.usecase.UpdateBudget
import br.com.minhasfinancas.domain.repository.BudgetRepository
import br.com.minhasfinancas.domain.repository.CategoryRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BudgetsModule {

    @Binds
    @Singleton
    abstract fun bindBudgetRepository(impl: BudgetRepositoryImpl): BudgetRepository

    companion object {
        @Provides
        fun provideBudgetDao(database: AppDatabase): BudgetDao = database.budgetDao()

        @Provides
        fun provideCreateBudget(
            repo: BudgetRepository,
            categoryRepo: CategoryRepository,
        ): CreateBudget = CreateBudget(repo, categoryRepo)

        @Provides
        fun provideUpdateBudget(
            repo: BudgetRepository,
            categoryRepo: CategoryRepository,
        ): UpdateBudget = UpdateBudget(repo, categoryRepo)
    }
}