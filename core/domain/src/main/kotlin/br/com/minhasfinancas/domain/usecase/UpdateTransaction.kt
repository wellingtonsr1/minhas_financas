package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.model.CategoryType
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.domain.model.TransactionStatus
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.repository.CategoryRepository
import br.com.minhasfinancas.domain.repository.TransactionDraft
import br.com.minhasfinancas.domain.repository.TransactionRepository
import javax.inject.Inject

class UpdateTransaction @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke(id: Long, draft: TransactionDraft): Result<Unit> = runCatching {
        val existing = transactionRepository.getTransactionById(id)
            ?: throw IllegalArgumentException("Lançamento não encontrado.")
        require(existing.status != TransactionStatus.CANCELLED) { "Lançamentos cancelados não podem ser editados." }
        require(!existing.kind.isTransfer && !draft.kind.isTransfer) { "Use a edição de transferências." }
        require(draft.description.isNotBlank()) { "Informe uma descrição." }
        require(draft.description.trim().length <= 120) { "A descrição deve ter no máximo 120 caracteres." }
        require(draft.amountCents > 0) { "O valor deve ser maior que zero." }
        require((draft.notes?.trim()?.length ?: 0) <= 500) { "As observações devem ter no máximo 500 caracteres." }

        val account = accountRepository.get(draft.accountId)
            ?: throw IllegalArgumentException("Conta não encontrada.")
        if (draft.accountId != existing.accountId) {
            require(account.status == AccountStatus.ACTIVE) { "Não é possível mover para uma conta arquivada." }
        }

        val category = categoryRepository.get(draft.categoryId)
            ?: throw IllegalArgumentException("Categoria não encontrada.")
        val expectedType = when (draft.kind) {
            LedgerEntryKind.INCOME -> CategoryType.INCOME
            LedgerEntryKind.EXPENSE -> CategoryType.EXPENSE
            else -> error("Tipo inválido")
        }
        require(category.type == expectedType) { "Categoria incompatível com o tipo de lançamento." }

        val normalized = draft.copy(
            description = draft.description.trim(),
            notes = draft.notes?.trim()?.takeIf { it.isNotEmpty() },
        )
        transactionRepository.updateTransaction(id, normalized)
    }
}
