package br.com.minhasfinancas.domain.usecase

import br.com.minhasfinancas.domain.model.AccountStatus
import br.com.minhasfinancas.domain.model.CardStatus
import br.com.minhasfinancas.domain.model.CategoryStatus
import br.com.minhasfinancas.domain.model.CategoryType
import br.com.minhasfinancas.domain.repository.AccountRepository
import br.com.minhasfinancas.domain.repository.CardDraft
import br.com.minhasfinancas.domain.repository.CardPurchaseDraft
import br.com.minhasfinancas.domain.repository.CardRepository
import br.com.minhasfinancas.domain.repository.CategoryRepository
import java.time.LocalDate
import javax.inject.Inject

class CreateCard @Inject constructor(
    private val cardRepository: CardRepository,
) {
    suspend operator fun invoke(draft: CardDraft): Result<Long> = runCatching {
        require(draft.name.isNotBlank()) { "Informe o nome do cartão." }
        require(draft.institution.isNotBlank()) { "Informe a instituição emissora." }
        require(draft.totalLimitCents > 0) { "O limite total deve ser maior que zero." }
        require(draft.closingDay in 1..31) { "Dia de fechamento inválido." }
        require(draft.dueDay in 1..31) { "Dia de vencimento inválido." }
        cardRepository.createCard(
            draft.copy(
                name = draft.name.trim(),
                institution = draft.institution.trim(),
                description = draft.description?.trim()?.takeIf { it.isNotEmpty() },
            ),
        )
    }
}

class UpdateCard @Inject constructor(
    private val cardRepository: CardRepository,
) {
    suspend operator fun invoke(cardId: Long, draft: CardDraft): Result<Unit> = runCatching {
        require(draft.name.isNotBlank()) { "Informe o nome do cartão." }
        require(draft.institution.isNotBlank()) { "Informe a instituição emissora." }
        require(draft.totalLimitCents > 0) { "O limite total deve ser maior que zero." }
        require(draft.closingDay in 1..31) { "Dia de fechamento inválido." }
        require(draft.dueDay in 1..31) { "Dia de vencimento inválido." }
        cardRepository.updateCard(
            cardId = cardId,
            draft = draft.copy(
                name = draft.name.trim(),
                institution = draft.institution.trim(),
                description = draft.description?.trim()?.takeIf { it.isNotEmpty() },
            ),
        )
    }
}

class ArchiveCard @Inject constructor(
    private val cardRepository: CardRepository,
) {
    suspend operator fun invoke(cardId: Long): Result<Unit> = runCatching {
        cardRepository.archiveCard(cardId)
    }
}

class RegisterCardPurchase @Inject constructor(
    private val cardRepository: CardRepository,
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke(draft: CardPurchaseDraft): Result<Long> = runCatching {
        require(draft.description.isNotBlank()) { "Informe a descrição da compra." }
        require(draft.totalAmountCents > 0) { "O valor total deve ser maior que zero." }
        require(draft.installmentsCount >= 1) { "A quantidade de parcelas deve ser pelo menos 1." }

        val card = cardRepository.getCardById(draft.cardId)
            ?: throw IllegalArgumentException("Cartão não encontrado.")
        require(card.status == CardStatus.ACTIVE) { "Não é possível comprar em um cartão arquivado." }

        val category = categoryRepository.get(draft.categoryId)
            ?: throw IllegalArgumentException("Categoria não encontrada.")
        require(category.status == CategoryStatus.ACTIVE) { "Categoria arquivada." }
        require(category.type == CategoryType.EXPENSE) { "Compras no cartão devem usar categoria de despesa." }

        cardRepository.registerPurchase(
            draft.copy(
                description = draft.description.trim(),
                merchant = draft.merchant?.trim()?.takeIf { it.isNotEmpty() },
                notes = draft.notes?.trim()?.takeIf { it.isNotEmpty() },
            ),
        )
    }
}

class CancelCardPurchase @Inject constructor(
    private val cardRepository: CardRepository,
) {
    suspend operator fun invoke(purchaseId: Long): Result<Unit> = runCatching {
        cardRepository.cancelPurchase(purchaseId)
    }
}

class PayCardInvoice @Inject constructor(
    private val cardRepository: CardRepository,
    private val accountRepository: AccountRepository,
) {
    suspend operator fun invoke(
        invoiceId: Long,
        accountId: Long,
        amountCents: Long,
        paymentDate: LocalDate,
        notes: String?,
    ): Result<Long> = runCatching {
        require(amountCents > 0) { "O valor do pagamento deve ser maior que zero." }
        val account = accountRepository.get(accountId)
            ?: throw IllegalArgumentException("Conta não encontrada.")
        require(account.status == AccountStatus.ACTIVE) { "Não é possível pagar com uma conta arquivada." }

        cardRepository.payInvoice(
            invoiceId = invoiceId,
            accountId = accountId,
            amountCents = amountCents,
            paymentDate = paymentDate,
            notes = notes?.trim()?.takeIf { it.isNotEmpty() },
        )
    }
}
