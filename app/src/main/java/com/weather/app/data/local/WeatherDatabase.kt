package com.weather.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_weather")
data class CachedWeatherEntity(
    @PrimaryKey val cityKey: String,
    val weatherJson: String,
    val forecastJson: String,
    val airQualityJson: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_cities")
data class FavoriteCityEntity(
    @PrimaryKey val cityKey: String,
    val name: String,
    val country: String,
    val lat: Double,
    val lon: Double,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val country: String = "",
    val searchedAt: Long = System.currentTimeMillis()
)

@Dao
interface WeatherDao {
    // Cache
    @Query("SELECT * FROM cached_weather WHERE cityKey = :key")
    suspend fun getCache(key: String): CachedWeatherEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCache(entity: CachedWeatherEntity)

    @Query("DELETE FROM cached_weather WHERE timestamp < :cutoff")
    suspend fun deleteOldCache(cutoff: Long)

    // Favorites
    @Query("SELECT * FROM favorite_cities ORDER BY addedAt DESC")
    fun getFavorites(): Flow<List<FavoriteCityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entity: FavoriteCityEntity)

    @Query("DELETE FROM favorite_cities WHERE cityKey = :key")
    suspend fun removeFavorite(key: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_cities WHERE cityKey = :key)")
    suspend fun isFavorite(key: String): Boolean

    // Search history
    @Query("SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT 8")
    fun getHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entity: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE query = :query")
    suspend fun deleteHistoryItem(query: String)

    @Query("DELETE FROM search_history")
    suspend fun clearHistory()
}

@Database(
    entities = [CachedWeatherEntity::class, FavoriteCityEntity::class, SearchHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun dao(): WeatherDao
}
