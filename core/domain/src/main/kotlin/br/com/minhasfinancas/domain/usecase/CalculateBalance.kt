package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.AccountBalance
import br.com.minhasfinancas.domain.model.AccountDraft
import br.com.minhasfinancas.domain.model.LedgerEntry

object CalculateBalance {
    fun of(draft: AccountDraft, entries: List<LedgerEntry>): AccountBalance =
        AccountBalance.of(draft.initialBalanceCents, entries)
}
