package br.com.minhasfinancas.domain.model

enum class TransactionStatus(val code: String) {
    SETTLED("SETTLED"),
    PENDING("PENDING"),
    CANCELLED("CANCELLED"),
    ;

    val affectsBalance: Boolean
        get() = this == SETTLED

    companion object {
        fun fromCode(code: String): TransactionStatus =
            entries.firstOrNull { it.code == code } ?: SETTLED
    }
}
