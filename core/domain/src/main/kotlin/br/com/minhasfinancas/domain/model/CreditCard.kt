package br.com.minhasfinancas.domain.model

import java.time.LocalDate

enum class CardBrand(val label: String) {
    VISA("Visa"),
    MASTERCARD("Mastercard"),
    ELO("Elo"),
    AMEX("American Express"),
    HIPERCARD("Hipercard"),
    OTHER("Outra"),
}

enum class CardStatus(val code: String) {
    ACTIVE("ACTIVE"),
    ARCHIVED("ARCHIVED"),
    ;

    companion object {
        fun fromCode(code: String): CardStatus =
            entries.firstOrNull { it.code == code } ?: ACTIVE
    }
}

enum class CardInvoiceStatus(val code: String) {
    OPEN("OPEN"),
    CLOSED("CLOSED"),
    PAID("PAID"),
    PARTIALLY_PAID("PARTIALLY_PAID"),
    OVERDUE("OVERDUE"),
    ;

    companion object {
        fun fromCode(code: String): CardInvoiceStatus =
            entries.firstOrNull { it.code == code } ?: OPEN
    }
}

data class CreditCard(
    val id: Long,
    val name: String,
    val institution: String,
    val brand: CardBrand,
    val totalLimitCents: Long,
    val closingDay: Int,
    val dueDay: Int,
    val colorArgb: Long,
    val iconKey: String,
    val description: String?,
    val status: CardStatus,
    val createdAt: Long,
    val archivedAt: Long? = null,
)

data class CardSummary(
    val card: CreditCard,
    val usedLimitCents: Long,
    val availableLimitCents: Long,
)

data class CardInvoice(
    val id: Long,
    val cardId: Long,
    val referenceYearMonth: String,
    val closingDate: LocalDate,
    val dueDate: LocalDate,
    val totalCents: Long,
    val paidCents: Long,
    val status: CardInvoiceStatus,
    val createdAt: Long,
)

data class CardPurchase(
    val id: Long,
    val cardId: Long,
    val categoryId: Long,
    val description: String,
    val merchant: String?,
    val totalAmountCents: Long,
    val installmentsCount: Int,
    val purchaseDate: LocalDate,
    val notes: String?,
    val status: String,
    val createdAt: Long,
)

data class CardInstallment(
    val id: Long,
    val purchaseId: Long,
    val invoiceId: Long,
    val installmentNumber: Int,
    val totalInstallments: Int,
    val amountCents: Long,
    val status: String,
)

data class CardPayment(
    val id: Long,
    val invoiceId: Long,
    val accountId: Long,
    val ledgerEntryId: Long,
    val amountCents: Long,
    val paymentDate: LocalDate,
    val notes: String?,
    val createdAt: Long,
)
