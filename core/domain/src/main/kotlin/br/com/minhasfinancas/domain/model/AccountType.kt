package br.com.minhasfinancas.domain.model

/**
 * Tipos de conta. O código é estável e fica gravado no banco.
 * Tipos novos podem ser adicionados sem migração destrutiva.
 */
enum class AccountType(val code: String) {
    CHECKING("CHECKING"),
    SAVINGS("SAVINGS"),
    CASH("CASH"),
    DIGITAL_PAYMENT("DIGITAL_PAYMENT"),
    INVESTMENT("INVESTMENT"),
    OTHER("OTHER"),
    ;

    companion object {
        fun fromCode(code: String): AccountType =
            entries.firstOrNull { it.code == code } ?: OTHER
    }
}
