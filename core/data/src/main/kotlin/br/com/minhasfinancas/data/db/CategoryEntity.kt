package br.com.minhasfinancas.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import br.com.minhasfinancas.domain.model.Category
import br.com.minhasfinancas.domain.model.CategoryStatus
import br.com.minhasfinancas.domain.model.CategoryType

@Entity(
    tableName = "categories",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["parentId"],
            onUpdate = ForeignKey.NO_ACTION,
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["type", "status"], name = "index_categories_type_status"),
        Index(value = ["parentId"], name = "index_categories_parentId"),
    ],
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val parentId: Long?,
    val colorArgb: Long,
    val iconKey: String,
    val status: String,
    val sortOrder: Int,
    val createdAt: Long,
    val archivedAt: Long?,
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    type = CategoryType.valueOf(type),
    parentId = parentId,
    colorArgb = colorArgb.toInt(),
    iconKey = iconKey,
    status = CategoryStatus.valueOf(status),
    sortOrder = sortOrder,
    createdAt = createdAt,
    archivedAt = archivedAt,
)

fun Category.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    type = type.name,
    parentId = parentId,
    colorArgb = colorArgb.toLong(),
    iconKey = iconKey,
    status = status.name,
    sortOrder = sortOrder,
    createdAt = createdAt,
    archivedAt = archivedAt,
)