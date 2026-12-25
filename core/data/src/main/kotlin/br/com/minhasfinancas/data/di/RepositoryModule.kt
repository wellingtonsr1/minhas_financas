package br.com.minhasfinancas.data.di

import br.com.minhasfinancas.data.repository.AppMetadataRepositoryImpl
import br.com.minhasfinancas.domain.repository.AppMetadataRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAppMetadataRepository(
        impl: AppMetadataRepositoryImpl,
    ): AppMetadataRepository
}
