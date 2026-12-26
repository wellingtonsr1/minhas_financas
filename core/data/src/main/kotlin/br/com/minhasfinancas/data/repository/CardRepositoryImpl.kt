package br.com.minhasfinancas.data.repository

import br.com.minhasfinancas.data.db.CardDao
import br.com.minhasfinancas.data.db.CreditCardEntity
import br.com.minhasfinancas.data.db.toDomain
import br.com.minhasfinancas.domain.model.CardInstallment
import br.com.minhasfinancas.domain.model.CardInvoice
import br.com.minhasfinancas.domain.model.CardPayment
import br.com.minhasfinancas.domain.model.CardPurchase
import br.com.minhasfinancas.domain.model.CardStatus
import br.com.minhasfinancas.domain.model.CardSummary
import br.com.minhasfinancas.domain.model.CreditCard
import br.com.minhasfinancas.domain.repository.CardDraft
import br.com.minhasfinancas.domain.repository.CardPurchaseDraft
import br.com.minhasfinancas.domain.repository.CardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class CardRepositoryImpl @Inject constructor(
    private val dao: CardDao,
) : CardRepository {

    override fun observeCardSummaries(): Flow<List<CardSummary>> =
        dao.observeCardSummaries().map { rows ->
            rows.map { row ->
                val card = row.card.toDomain()
                CardSummary(
                    card = card,
                    usedLimitCents = row.usedLimitCents,
                    availableLimitCents = card.totalLimitCents - row.usedLimitCents,
                )
            }
        }

    override fun observeCardById(cardId: Long): Flow<CardSummary?> =
        dao.observeCardSummaryById(cardId).map { row ->
            row?.let {
                val card = it.card.toDomain()
                CardSummary(
                    card = card,
                    usedLimitCents = it.usedLimitCents,
                    availableLimitCents = card.totalLimitCents - it.usedLimitCents,
                )
            }
        }

    override suspend fun getCardById(cardId: Long): CreditCard? =
        dao.getCardById(cardId)?.toDomain()

    override suspend fun createCard(draft: CardDraft): Long =
        dao.insertCard(
            CreditCardEntity(
                name = draft.name,
                institution = draft.institution,
                brand = draft.brand.name,
                totalLimitCents = draft.totalLimitCents,
                closingDay = draft.closingDay,
                dueDay = draft.dueDay,
                colorArgb = draft.colorArgb,
                iconKey = draft.iconKey,
                description = draft.description,
                status = CardStatus.ACTIVE.code,
                createdAt = System.currentTimeMillis(),
            ),
        )

    override suspend fun updateCard(cardId: Long, draft: CardDraft) {
        dao.updateCard(
            cardId = cardId,
            name = draft.name,
            institution = draft.institution,
            brand = draft.brand.name,
            totalLimitCents = draft.totalLimitCents,
            closingDay = draft.closingDay,
            dueDay = draft.dueDay,
            colorArgb = draft.colorArgb,
            iconKey = draft.iconKey,
            description = draft.description,
        )
    }

    override suspend fun archiveCard(cardId: Long) {
        dao.updateCardStatus(cardId, CardStatus.ARCHIVED.code, System.currentTimeMillis())
    }

    override suspend fun reactivateCard(cardId: Long) {
        dao.updateCardStatus(cardId, CardStatus.ACTIVE.code, null)
    }

    override fun observeInvoices(cardId: Long): Flow<List<CardInvoice>> =
        dao.observeInvoices(cardId).map { list -> list.map { it.toDomain() } }

    override fun observeInvoiceById(invoiceId: Long): Flow<CardInvoice?> =
        dao.observeInvoiceById(invoiceId).map { it?.toDomain() }

    override fun observeInvoiceInstallments(invoiceId: Long): Flow<List<CardInstallment>> =
        dao.observeInvoiceInstallments(invoiceId).map { list -> list.map { it.toDomain() } }

    override fun observeInvoicePayments(invoiceId: Long): Flow<List<CardPayment>> =
        dao.observeInvoicePayments(invoiceId).map { list -> list.map { it.toDomain() } }

    override fun observePurchases(cardId: Long): Flow<List<CardPurchase>> =
        dao.observePurchases(cardId).map { list -> list.map { it.toDomain() } }

    override suspend fun registerPurchase(draft: CardPurchaseDraft): Long =
        dao.registerPurchaseAtomically(draft, System.currentTimeMillis())

    override suspend fun cancelPurchase(purchaseId: Long) {
        dao.cancelPurchaseAtomically(purchaseId)
    }

    override suspend fun payInvoice(
        invoiceId: Long,
        accountId: Long,
        amountCents: Long,
        paymentDate: LocalDate,
        notes: String?,
    ): Long = dao.payInvoiceAtomically(
        invoiceId = invoiceId,
        accountId = accountId,
        amountCents = amountCents,
        paymentDate = paymentDate,
        notes = notes,
        now = System.currentTimeMillis(),
    )
}
