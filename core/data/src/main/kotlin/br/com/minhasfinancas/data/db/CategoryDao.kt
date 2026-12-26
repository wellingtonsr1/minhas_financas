package br.com.minhasfinancas.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Query(
        """
        SELECT * FROM categories
        WHERE (:type IS NULL OR type = :type)
          AND (:status IS NULL OR status = :status)
        ORDER BY sortOrder ASC, name ASC
        """,
    )
    fun observeAll(type: String?, status: String?): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    fun observeById(id: Long): Flow<CategoryEntity?>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: Long): CategoryEntity?

    @Query("SELECT * FROM categories WHERE parentId = :parentId")
    fun observeChildren(parentId: Long): Flow<List<CategoryEntity>>

    @Insert
    suspend fun insert(entity: CategoryEntity): Long

    @Update
    suspend fun update(entity: CategoryEntity)

    @Query("UPDATE categories SET status = 'ARCHIVED', archivedAt = :archivedAt WHERE id = :id")
    suspend fun archive(id: Long, archivedAt: Long)

    @Query("UPDATE categories SET status = 'ACTIVE', archivedAt = NULL WHERE id = :id")
    suspend fun reactivate(id: Long)

    @Query(
        """
        SELECT COUNT(*) FROM categories
        WHERE status = 'ACTIVE'
          AND type = :type
          AND LOWER(TRIM(name)) = LOWER(TRIM(:name))
          AND ((:parentId IS NULL AND parentId IS NULL) OR parentId = :parentId)
          AND (:excludeId IS NULL OR id <> :excludeId)
        """,
    )
    suspend fun countDuplicate(name: String, type: String, parentId: Long?, excludeId: Long?): Int
}