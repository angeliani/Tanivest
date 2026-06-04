package com.tanivest.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "portfolios")
data class PortfolioEntity(
    @PrimaryKey
    @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "user_email") val userEmail: String,
    @ColumnInfo(name = "project_id") val projectId: Long,
    @ColumnInfo(name = "lots_owned") val lotsOwned: Int,
    @ColumnInfo(name = "total_investment") val totalInvestment: Long,
    @ColumnInfo(name = "project_title") val projectTitle: String = "",
    @ColumnInfo(name = "project_category") val projectCategory: String = "",
    @ColumnInfo(name = "project_location") val projectLocation: String = "",
    @ColumnInfo(name = "price_per_lot") val pricePerLot: Long = 0L,
    @ColumnInfo(name = "roi_percentage") val roiPercentage: Float = 0f,
    @ColumnInfo(name = "tenor_months") val tenorMonths: Int = 0,
    @ColumnInfo(name = "mentor_name") val mentorName: String = ""
)

@Dao
interface PortfolioDao {

    // Flow untuk observasi real-time (dipakai collectAsState)
    @Query("SELECT * FROM portfolios WHERE user_email = :email")
    fun getPortfolioByEmail(email: String): Flow<List<PortfolioEntity>>

    // Suspend (one-shot) untuk offline fallback — tidak blocking UI
    @Query("SELECT * FROM portfolios WHERE user_email = :email")
    suspend fun getCachedPortfolios(email: String): List<PortfolioEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(portfolios: List<PortfolioEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(portfolio: PortfolioEntity)

    @Query("DELETE FROM portfolios WHERE user_email = :email")
    suspend fun deleteByEmail(email: String)

    @Query("SELECT SUM(total_investment) FROM portfolios WHERE user_email = :email")
    suspend fun getTotalInvestment(email: String): Long?
}

@Database(entities = [PortfolioEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun portfolioDao(): PortfolioDao
}
