package br.com.minhasfinancas.domain.model

enum class LedgerEntryKind(val code: String) {
    INCOME("INCOME"),
    EXPENSE("EXPENSE"),
    TRANSFER_IN("TRANSFER_IN"),
    TRANSFER_OUT("TRANSFER_OUT"),
    ;

    val isTransfer: Boolean
        get() = this == TRANSFER_IN || this == TRANSFER_OUT

    companion object {
        fun fromCode(code: String): LedgerEntryKind =
            entries.firstOrNull { it.code == code } ?: INCOME
    }
}
