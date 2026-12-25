package br.com.minhasfinancas.data.di

import br.com.minhasfinancas.data.db.AccountDao
import br.com.minhasfinancas.data.db.AppDatabase
import br.com.minhasfinancas.data.db.LedgerEntryDao
import br.com.minhasfinancas.data.db.TransferDao
import br.com.minhasfinancas.data.repository.AccountRepositoryImpl
import br.com.minhasfinancas.data.repository.LedgerRepositoryImpl
import br.com.minhasfinancas.data.repository.TransferRepositoryImpl
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.repository.LedgerRepository
import br.com.minhasfinancas.domain.repository.TransferRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AccountsModule {

    @Binds
    @Singleton
    abstract fun bindAccountRepository(impl: AccountRepositoryImpl): AccountRepository

    @Binds
    @Singleton
    abstract fun bindLedgerRepository(impl: LedgerRepositoryImpl): LedgerRepository

    @Binds
    @Singleton
    abstract fun bindTransferRepository(impl: TransferRepositoryImpl): TransferRepository

    companion object {
        @Provides
        fun provideAccountDao(database: AppDatabase): AccountDao = database.accountDao()

        @Provides
        fun provideTransferDao(database: AppDatabase): TransferDao = database.transferDao()

        @Provides
        fun provideLedgerEntryDao(database: AppDatabase): LedgerEntryDao = database.ledgerEntryDao()
    }
}
