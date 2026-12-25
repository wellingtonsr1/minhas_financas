package br.com.minhasfinancas.domain.repository

import br.com.minhasfinancas.domain.model.Transfer
import br.com.minhasfinancas.domain.model.TransferRequest

interface TransferRepository {
    /**
     * Grava a transferência e os dois lançamentos vinculados na mesma transação.
     * Repetir o mesmo requestId não cria uma segunda operação.
     */
    suspend fun create(request: TransferRequest): Long

    suspend fun get(id: Long): Transfer?
}
