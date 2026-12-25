package br.com.minhasfinancas.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_metadata")
data class AppMetadataEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val schemaVersion: Int,
    val createdAt: Long,
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
