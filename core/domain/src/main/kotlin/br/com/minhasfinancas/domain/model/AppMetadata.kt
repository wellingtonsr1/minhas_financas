package br.com.minhasfinancas.domain.model

/**
 * Registro interno de fundação. Não contém dados financeiros.
 */
data class AppMetadata(
    val schemaVersion: Int,
    val createdAt: Long,
)
