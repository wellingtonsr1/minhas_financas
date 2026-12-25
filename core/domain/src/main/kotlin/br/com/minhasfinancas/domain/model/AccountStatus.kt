package br.com.minhasfinancas.domain.model

enum class AccountStatus(val code: String) {
    ACTIVE("ACTIVE"),
    ARCHIVED("ARCHIVED"),
    ;

    companion object {
        fun fromCode(code: String): AccountStatus =
            entries.firstOrNull { it.code == code } ?: ACTIVE
    }
}
