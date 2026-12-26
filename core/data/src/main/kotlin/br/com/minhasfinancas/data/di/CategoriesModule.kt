package br.com.minhasfinancas.data.di

import br.com.minhasfinancas.data.db.CategoryDao
import br.com.minhasfinancas.data.repository.CategoryRepositoryImpl
import br.com.minhasfinancas.domain.repository.CategoryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CategoriesModule {

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository
}