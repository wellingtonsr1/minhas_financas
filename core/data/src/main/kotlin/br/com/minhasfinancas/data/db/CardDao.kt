package br.com.minhasfinancas.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import br.com.minhasfinancas.domain.model.CardInvoiceStatus
import br.com.minhasfinancas.domain.model.LedgerEntryKind
import br.com.minhasfinancas.domain.model.TransactionStatus
import br.com.minhasfinancas.domain.repository.CardPurchaseDraft
import br.com.minhasfinancas.domain.usecase.CardInstallmentCalculator
import br.com.minhasfinancas.domain.usecase.CardInvoiceCycle
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface CardDao {

    @Query(
        """
        SELECT c.*, COALESCE(
            (SELECT SUM(i.amountCents)
             FROM card_installments i
             INNER JOIN card_invoices inv ON inv.id = i.invoiceId
             WHERE inv.cardId = c.id AND i.status = 'ACTIVE' AND inv.status != 'PAID'),
            0
        ) AS usedLimitCents
        FROM credit_cards c
        ORDER BY c.status ASC, c.name ASC
        """,
    )
    fun observeCardSummaries(): Flow<List<CardSummaryRow>>

    @Query(
        """
        SELECT c.*, COALESCE(
            (SELECT SUM(i.amountCents)
             FROM card_installments i
             INNER JOIN card_invoices inv ON inv.id = i.invoiceId
             WHERE inv.cardId = c.id AND i.status = 'ACTIVE' AND inv.status != 'PAID'),
            0
        ) AS usedLimitCents
        FROM credit_cards c
        WHERE c.id = :cardId
        """,
    )
    fun observeCardSummaryById(cardId: Long): Flow<CardSummaryRow?>

    @Query("SELECT * FROM credit_cards WHERE id = :cardId")
    suspend fun getCardById(cardId: Long): CreditCardEntity?

    @Insert
    suspend fun insertCard(entity: CreditCardEntity): Long

    @Query(
        """
        UPDATE credit_cards
        SET name = :name, institution = :institution, brand = :brand,
            totalLimitCents = :totalLimitCents, closingDay = :closingDay,
            dueDay = :dueDay, colorArgb = :colorArgb, iconKey = :iconKey,
            description = :description
        WHERE id = :cardId
        """,
    )
    suspend fun updateCard(
        cardId: Long,
        name: String,
        institution: String,
        brand: String,
        totalLimitCents: Long,
        closingDay: Int,
        dueDay: Int,
        colorArgb: Long,
        iconKey: String,
        description: String?,
    )

    @Query("UPDATE credit_cards SET status = :status, archivedAt = :archivedAt WHERE id = :cardId")
    suspend fun updateCardStatus(cardId: Long, status: String, archivedAt: Long?)

    @Query(
        """
        SELECT inv.*, COALESCE(
            (SELECT SUM(i.amountCents) FROM card_installments i WHERE i.invoiceId = inv.id AND i.status = 'ACTIVE'),
            0
        ) AS totalCents
        FROM card_invoices inv
        WHERE inv.cardId = :cardId
        ORDER BY inv.referenceYearMonth DESC
        """,
    )
    fun observeInvoices(cardId: Long): Flow<List<CardInvoiceWithTotalRow>>

    @Query(
        """
        SELECT inv.*, COALESCE(
            (SELECT SUM(i.amountCents) FROM card_installments i WHERE i.invoiceId = inv.id AND i.status = 'ACTIVE'),
            0
        ) AS totalCents
        FROM card_invoices inv
        WHERE inv.id = :invoiceId
        """,
    )
    fun observeInvoiceById(invoiceId: Long): Flow<CardInvoiceWithTotalRow?>

    @Query("SELECT * FROM card_invoices WHERE cardId = :cardId AND referenceYearMonth = :ym")
    suspend fun getInvoiceByCardAndYm(cardId: Long, ym: String): CardInvoiceEntity?

    @Query("SELECT * FROM card_invoices WHERE id = :invoiceId")
    suspend fun getInvoiceById(invoiceId: Long): CardInvoiceEntity?

    @Query("SELECT COALESCE(SUM(amountCents), 0) FROM card_installments WHERE invoiceId = :invoiceId AND status = 'ACTIVE'")
    suspend fun getInvoiceTotalCents(invoiceId: Long): Long

    @Insert
    suspend fun insertInvoice(entity: CardInvoiceEntity): Long

    @Query("UPDATE card_invoices SET paidCents = :paidCents, status = :status WHERE id = :invoiceId")
    suspend fun updateInvoicePayment(invoiceId: Long, paidCents: Long, status: String)

    @Query("SELECT * FROM card_installments WHERE invoiceId = :invoiceId ORDER BY installmentNumber ASC")
    fun observeInvoiceInstallments(invoiceId: Long): Flow<List<CardInstallmentEntity>>

    @Query("SELECT * FROM card_payments WHERE invoiceId = :invoiceId ORDER BY paymentEpochDay DESC, id DESC")
    fun observeInvoicePayments(invoiceId: Long): Flow<List<CardPaymentEntity>>

    @Query(
        """
        SELECT i.amountCents AS amountCents,
               p.categoryId AS categoryId,
               inv.dueEpochDay AS dueEpochDay
        FROM card_installments i
        INNER JOIN card_purchases p ON p.id = i.purchaseId
        INNER JOIN card_invoices inv ON inv.id = i.invoiceId
        WHERE i.status = 'ACTIVE'
          AND inv.dueEpochDay >= :fromDay
          AND inv.dueEpochDay <= :toDay
        """,
    )
    suspend fun getActiveInstallmentSpendsInRange(fromDay: Long, toDay: Long): List<CardInstallmentSpendRow>

    @Query("SELECT * FROM card_purchases WHERE cardId = :cardId ORDER BY purchaseEpochDay DESC, id DESC")
    fun observePurchases(cardId: Long): Flow<List<CardPurchaseEntity>>

    @Insert
    suspend fun insertPurchase(entity: CardPurchaseEntity): Long

    @Insert
    suspend fun insertInstallment(entity: CardInstallmentEntity): Long

    @Insert
    suspend fun insertPayment(entity: CardPaymentEntity): Long

    @Insert
    suspend fun insertLedgerEntry(entity: LedgerEntryEntity): Long

    @Query("UPDATE card_purchases SET status = 'CANCELLED' WHERE id = :purchaseId")
    suspend fun markPurchaseCancelled(purchaseId: Long)

    @Query("UPDATE card_installments SET status = 'CANCELLED' WHERE purchaseId = :purchaseId")
    suspend fun markInstallmentsCancelled(purchaseId: Long)

    @Transaction
    suspend fun registerPurchaseAtomically(draft: CardPurchaseDraft, now: Long): Long {
        val card = getCardById(draft.cardId) ?: error("Cartão não encontrado.")
        val purchaseId = insertPurchase(
            CardPurchaseEntity(
                cardId = draft.cardId,
                categoryId = draft.categoryId,
                description = draft.description,
                merchant = draft.merchant,
                totalAmountCents = draft.totalAmountCents,
                installmentsCount = draft.installmentsCount,
                purchaseEpochDay = draft.purchaseDate.toEpochDay(),
                notes = draft.notes,
                status = "ACTIVE",
                createdAt = now,
            ),
        )

        val parts = CardInstallmentCalculator.split(draft.totalAmountCents, draft.installmentsCount)
        val firstYm = CardInvoiceCycle.invoiceYearMonth(draft.purchaseDate, card.closingDay)

        parts.forEachIndexed { index, amountCents ->
            val ym = firstYm.plusMonths(index.toLong())
            val ymString = ym.toString()
            val invoiceId = getInvoiceByCardAndYm(card.id, ymString)?.id ?: insertInvoice(
                CardInvoiceEntity(
                    cardId = card.id,
                    referenceYearMonth = ymString,
                    closingEpochDay = CardInvoiceCycle.closingDateFor(ym, card.closingDay).toEpochDay(),
                    dueEpochDay = CardInvoiceCycle.dueDateFor(ym, card.closingDay, card.dueDay).toEpochDay(),
                    status = CardInvoiceStatus.OPEN.code,
                    paidCents = 0L,
                    createdAt = now,
                ),
            )
            insertInstallment(
                CardInstallmentEntity(
                    purchaseId = purchaseId,
                    invoiceId = invoiceId,
                    installmentNumber = index + 1,
                    totalInstallments = draft.installmentsCount,
                    amountCents = amountCents,
                    status = "ACTIVE",
                ),
            )
        }
        return purchaseId
    }

    @Transaction
    suspend fun cancelPurchaseAtomically(purchaseId: Long) {
        markPurchaseCancelled(purchaseId)
        markInstallmentsCancelled(purchaseId)
    }

    @Transaction
    suspend fun payInvoiceAtomically(
        invoiceId: Long,
        accountId: Long,
        amountCents: Long,
        paymentDate: LocalDate,
        notes: String?,
        now: Long,
    ): Long {
        val invoice = getInvoiceById(invoiceId) ?: error("Fatura não encontrada.")
        val card = getCardById(invoice.cardId) ?: error("Cartão não encontrado.")
        val ledgerId = insertLedgerEntry(
            LedgerEntryEntity(
                accountId = accountId,
                kind = LedgerEntryKind.CARD_PAYMENT.code,
                amountCents = -amountCents,
                occurredOnEpochDay = paymentDate.toEpochDay(),
                description = "Pagamento fatura ${card.name} (${invoice.referenceYearMonth})",
                transferId = null,
                createdAt = now,
                notes = notes,
                status = TransactionStatus.SETTLED.code,
                updatedAt = now,
            ),
        )
        val paymentId = insertPayment(
            CardPaymentEntity(
                invoiceId = invoiceId,
                accountId = accountId,
                ledgerEntryId = ledgerId,
                amountCents = amountCents,
                paymentEpochDay = paymentDate.toEpochDay(),
                notes = notes,
                createdAt = now,
            ),
        )
        val newPaid = invoice.paidCents + amountCents
        val total = getInvoiceTotalCents(invoiceId)
        val newStatus = if (newPaid >= total) CardInvoiceStatus.PAID else CardInvoiceStatus.PARTIALLY_PAID
        updateInvoicePayment(invoiceId, newPaid, newStatus.code)
        return paymentId
    }
}
