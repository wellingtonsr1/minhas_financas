package br.com.minhasfinancas.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TransferDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: TransferEntity): Long

    @Query("SELECT * FROM transfers WHERE requestId = :requestId")
    suspend fun getByRequestId(requestId: String): TransferEntity?

    @Query("SELECT * FROM transfers WHERE id = :id")
    suspend fun getById(id: Long): TransferEntity?
}
