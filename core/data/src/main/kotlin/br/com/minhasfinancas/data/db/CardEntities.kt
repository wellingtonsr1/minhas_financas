package br.com.minhasfinancas.data.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import br.com.minhasfinancas.domain.model.CardBrand
import br.com.minhasfinancas.domain.model.CardInstallment
import br.com.minhasfinancas.domain.model.CardInvoice
import br.com.minhasfinancas.domain.model.CardInvoiceStatus
import br.com.minhasfinancas.domain.model.CardPayment
import br.com.minhasfinancas.domain.model.CardPurchase
import br.com.minhasfinancas.domain.model.CardStatus
import br.com.minhasfinancas.domain.model.CreditCard
import java.time.LocalDate

@Entity(
    tableName = "credit_cards",
    indices = [
        Index(value = ["status"], name = "index_credit_cards_status"),
    ],
)
data class CreditCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val institution: String,
    val brand: String,
    val totalLimitCents: Long,
    val closingDay: Int,
    val dueDay: Int,
    val colorArgb: Long,
    val iconKey: String,
    val description: String?,
    val status: String,
    val createdAt: Long,
    val archivedAt: Long? = null,
)

data class CardSummaryRow(
    @Embedded val card: CreditCardEntity,
    val usedLimitCents: Long,
)

@Entity(
    tableName = "card_invoices",
    foreignKeys = [
        ForeignKey(
            entity = CreditCardEntity::class,
            parentColumns = ["id"],
            childColumns = ["cardId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["cardId", "referenceYearMonth"], unique = true, name = "index_card_invoices_card_ym"),
    ],
)
data class CardInvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cardId: Long,
    val referenceYearMonth: String,
    val closingEpochDay: Long,
    val dueEpochDay: Long,
    val status: String,
    val paidCents: Long,
    val createdAt: Long,
)

data class CardInvoiceWithTotalRow(
    @Embedded val invoice: CardInvoiceEntity,
    val totalCents: Long,
)

@Entity(
    tableName = "card_purchases",
    foreignKeys = [
        ForeignKey(
            entity = CreditCardEntity::class,
            parentColumns = ["id"],
            childColumns = ["cardId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["cardId"], name = "index_card_purchases_card"),
        Index(value = ["categoryId"], name = "index_card_purchases_category"),
    ],
)
data class CardPurchaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cardId: Long,
    val categoryId: Long,
    val description: String,
    val merchant: String?,
    val totalAmountCents: Long,
    val installmentsCount: Int,
    val purchaseEpochDay: Long,
    val notes: String?,
    val status: String,
    val createdAt: Long,
)

@Entity(
    tableName = "card_installments",
    foreignKeys = [
        ForeignKey(
            entity = CardPurchaseEntity::class,
            parentColumns = ["id"],
            childColumns = ["purchaseId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = CardInvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["purchaseId"], name = "index_card_installments_purchase"),
        Index(value = ["invoiceId"], name = "index_card_installments_invoice"),
    ],
)
data class CardInstallmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val purchaseId: Long,
    val invoiceId: Long,
    val installmentNumber: Int,
    val totalInstallments: Int,
    val amountCents: Long,
    val status: String,
)

@Entity(
    tableName = "card_payments",
    foreignKeys = [
        ForeignKey(
            entity = CardInvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = LedgerEntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["ledgerEntryId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["invoiceId"], name = "index_card_payments_invoice"),
        Index(value = ["accountId"], name = "index_card_payments_account"),
        Index(value = ["ledgerEntryId"], name = "index_card_payments_ledger"),
    ],
)
data class CardPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceId: Long,
    val accountId: Long,
    val ledgerEntryId: Long,
    val amountCents: Long,
    val paymentEpochDay: Long,
    val notes: String?,
    val createdAt: Long,
)

fun CreditCardEntity.toDomain(): CreditCard = CreditCard(
    id = id,
    name = name,
    institution = institution,
    brand = CardBrand.entries.firstOrNull { it.name == brand } ?: CardBrand.OTHER,
    totalLimitCents = totalLimitCents,
    closingDay = closingDay,
    dueDay = dueDay,
    colorArgb = colorArgb,
    iconKey = iconKey,
    description = description,
    status = CardStatus.fromCode(status),
    createdAt = createdAt,
    archivedAt = archivedAt,
)

fun CardInvoiceWithTotalRow.toDomain(): CardInvoice = CardInvoice(
    id = invoice.id,
    cardId = invoice.cardId,
    referenceYearMonth = invoice.referenceYearMonth,
    closingDate = LocalDate.ofEpochDay(invoice.closingEpochDay),
    dueDate = LocalDate.ofEpochDay(invoice.dueEpochDay),
    totalCents = totalCents,
    paidCents = invoice.paidCents,
    status = CardInvoiceStatus.fromCode(invoice.status),
    createdAt = invoice.createdAt,
)

fun CardPurchaseEntity.toDomain(): CardPurchase = CardPurchase(
    id = id,
    cardId = cardId,
    categoryId = categoryId,
    description = description,
    merchant = merchant,
    totalAmountCents = totalAmountCents,
    installmentsCount = installmentsCount,
    purchaseDate = LocalDate.ofEpochDay(purchaseEpochDay),
    notes = notes,
    status = status,
    createdAt = createdAt,
)

fun CardInstallmentEntity.toDomain(): CardInstallment = CardInstallment(
    id = id,
    purchaseId = purchaseId,
    invoiceId = invoiceId,
    installmentNumber = installmentNumber,
    totalInstallments = totalInstallments,
    amountCents = amountCents,
    status = status,
)

fun CardPaymentEntity.toDomain(): CardPayment = CardPayment(
    id = id,
    invoiceId = invoiceId,
    accountId = accountId,
    ledgerEntryId = ledgerEntryId,
    amountCents = amountCents,
    paymentDate = LocalDate.ofEpochDay(paymentEpochDay),
    notes = notes,
    createdAt = createdAt,
)
