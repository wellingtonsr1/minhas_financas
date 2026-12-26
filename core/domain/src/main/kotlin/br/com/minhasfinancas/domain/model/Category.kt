package br.com.minhasfinancas.domain.model

data class Category(
    val id: Long = 0L,
    val name: String,
    val type: CategoryType,
    val parentId: Long? = null,
    val colorArgb: Int,
    val iconKey: String,
    val status: CategoryStatus = CategoryStatus.ACTIVE,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val archivedAt: Long? = null,
)