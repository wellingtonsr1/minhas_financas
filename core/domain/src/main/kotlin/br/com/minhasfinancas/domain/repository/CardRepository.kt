package br.com.minhasfinancas.domain.repository

import br.com.minhasfinancas.domain.model.CardBrand
import br.com.minhasfinancas.domain.model.CardInstallment
import br.com.minhasfinancas.domain.model.CardInvoice
import br.com.minhasfinancas.domain.model.CardPayment
import br.com.minhasfinancas.domain.model.CardPurchase
import br.com.minhasfinancas.domain.model.CardSummary
import br.com.minhasfinancas.domain.model.CreditCard
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

data class CardDraft(
    val name: String,
    val institution: String,
    val brand: CardBrand,
    val totalLimitCents: Long,
    val closingDay: Int,
    val dueDay: Int,
    val colorArgb: Long,
    val iconKey: String,
    val description: String?,
)

data class CardPurchaseDraft(
    val cardId: Long,
    val categoryId: Long,
    val description: String,
    val merchant: String?,
    val totalAmountCents: Long,
    val installmentsCount: Int,
    val purchaseDate: LocalDate,
    val notes: String?,
)

interface CardRepository {
    fun observeCardSummaries(): Flow<List<CardSummary>>
    fun observeCardById(cardId: Long): Flow<CardSummary?>
    suspend fun getCardById(cardId: Long): CreditCard?
    suspend fun createCard(draft: CardDraft): Long
    suspend fun updateCard(cardId: Long, draft: CardDraft)
    suspend fun archiveCard(cardId: Long)
    suspend fun reactivateCard(cardId: Long)

    fun observeInvoices(cardId: Long): Flow<List<CardInvoice>>
    fun observeInvoiceById(invoiceId: Long): Flow<CardInvoice?>
    fun observeInvoiceInstallments(invoiceId: Long): Flow<List<CardInstallment>>
    fun observeInvoicePayments(invoiceId: Long): Flow<List<CardPayment>>
    fun observePurchases(cardId: Long): Flow<List<CardPurchase>>

    suspend fun registerPurchase(draft: CardPurchaseDraft): Long
    suspend fun cancelPurchase(purchaseId: Long)
    suspend fun payInvoice(
        invoiceId: Long,
        accountId: Long,
        amountCents: Long,
        paymentDate: LocalDate,
        notes: String?,
    ): Long
}
