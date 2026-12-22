package com.fridgely.app.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import com.fridgely.app.domain.model.AppSettings
import com.fridgely.app.domain.model.Category
import com.fridgely.app.domain.model.Compartment
import com.fridgely.app.domain.model.FoodItem
import com.fridgely.app.domain.model.Freshness
import com.fridgely.app.domain.model.Role
import com.fridgely.app.domain.model.User
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val role: String,
    val passwordHash: String,
    val passwordSalt: String
)

@Entity(
    tableName = "food_items",
    indices = [Index(value = ["ownerId", "compartment"])]
)
data class FoodItemEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val name: String,
    val category: String,
    val compartment: String,
    val purchasedAtEpochDay: Long,
    val expiresAtEpochDay: Long?,
    val usedPercent: Int,
    val freshness: String?
) {
    fun toDomain() = FoodItem(
        id = id,
        ownerId = ownerId,
        name = name,
        category = enumOrDefault<Category>(category, Category.OTHER),
        compartment = enumOrDefault<Compartment>(compartment, Compartment.FRIDGE),
        purchasedAt = LocalDate.ofEpochDay(purchasedAtEpochDay),
        expiresAt = expiresAtEpochDay?.let(LocalDate::ofEpochDay),
        usedPercent = usedPercent,
        freshness = freshness?.let { enumOrNull<Freshness>(it) }
    )
}

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val expiryWarningDays: Int = 2,
    val registrationOpen: Boolean = true
) {
    fun toDomain() = AppSettings(expiryWarningDays, registrationOpen)

    companion object {
        const val SINGLETON_ID = 1
    }
}

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY fullName COLLATE NOCASE")
    fun observeAll(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(user: UserEntity): Long
}

@Dao
interface FoodItemDao {
    @Query(
        "SELECT * FROM food_items " +
            "WHERE ownerId = :ownerId AND compartment = :compartment " +
            "ORDER BY purchasedAtEpochDay, name COLLATE NOCASE"
    )
    fun observeByOwnerAndCompartment(
        ownerId: String,
        compartment: String
    ): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items WHERE id = :id AND ownerId = :ownerId LIMIT 1")
    suspend fun findOwnedItem(id: String, ownerId: String): FoodItemEntity?

    @Insert
    suspend fun insert(item: FoodItemEntity)

    @Update
    suspend fun update(item: FoodItemEntity): Int

    @Query("DELETE FROM food_items WHERE id = :id AND ownerId = :ownerId")
    suspend fun deleteOwnedItem(id: String, ownerId: String): Int
}

@Dao
interface AppSettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = :id LIMIT 1")
    fun observe(id: Int = AppSettingsEntity.SINGLETON_ID): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = :id LIMIT 1")
    suspend fun get(id: Int = AppSettingsEntity.SINGLETON_ID): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(settings: AppSettingsEntity)
}

fun UserEntity.toDomain() = User(
    id = id,
    fullName = fullName,
    email = email,
    role = enumOrDefault(role, Role.USER)
)

private inline fun <reified T : Enum<T>> enumOrDefault(value: String, default: T): T =
    enumValues<T>().firstOrNull { it.name == value } ?: default

private inline fun <reified T : Enum<T>> enumOrNull(value: String): T? =
    enumValues<T>().firstOrNull { it.name == value }
