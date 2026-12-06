package shop.jokerx.qbank.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

@Entity(tableName = "cached_mistakes")
data class MistakeEntity(
    @PrimaryKey val id: String,
    val prompt: String,
    val moduleName: String?,
    val explanation: String?,
    val pendingResolveSync: Boolean = false,
    val cachedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_materials")
data class StudyMaterialEntity(
    @PrimaryKey val id: String,
    val moduleSlug: String,
    val title: String,
    val summary: String?,
    val completed: Boolean = false,
    val cachedAtMs: Long = System.currentTimeMillis()
)

@Dao
interface OfflineStudyDao {
    @Query("SELECT * FROM cached_mistakes WHERE pendingResolveSync = 0 ORDER BY cachedAtMs DESC")
    suspend fun getVisibleMistakes(): List<MistakeEntity>

    @Query("SELECT * FROM cached_mistakes WHERE pendingResolveSync = 1")
    suspend fun getPendingResolvedMistakes(): List<MistakeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMistakes(items: List<MistakeEntity>)

    @Query("UPDATE cached_mistakes SET pendingResolveSync = 1 WHERE id = :id")
    suspend fun markMistakePendingSync(id: String)

    @Query("DELETE FROM cached_mistakes WHERE id = :id")
    suspend fun deleteMistake(id: String)

    @Query("SELECT * FROM cached_materials WHERE moduleSlug = :slug")
    suspend fun getMaterialsByModule(slug: String): List<StudyMaterialEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMaterials(items: List<StudyMaterialEntity>)

    @Query("UPDATE cached_materials SET completed = :completed WHERE id = :id")
    suspend fun updateMaterialCompleted(id: String, completed: Boolean)

    @Query("DELETE FROM cached_mistakes")
    suspend fun clearMistakes()

    @Query("DELETE FROM cached_materials")
    suspend fun clearMaterials()
}
