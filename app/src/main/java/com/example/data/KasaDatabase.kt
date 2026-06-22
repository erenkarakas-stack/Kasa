package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bank_accounts")
data class BankAccount(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bankName: String,
    val accountName: String,
    val balance: Double, // Mevcut bakiye (eksi değer alabilir)
    val overdraftLimit: Double, // KMH / Eksi hesap limiti (pozitif miktar)
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "credit_cards")
data class CreditCard(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cardName: String,
    val totalLimit: Double, // Kredi kartı toplam limiti
    val currentDebt: Double, // Güncel borç miktarı
    val statementDay: Int, // Hesap kesim günü (aylık, örn: 15)
    val dueDay: Int, // Son ödeme günü (aylık, örn: 25)
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "password_entries")
data class PasswordEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String, // Başlık (örn: Garanti Mobil, Gmail)
    val username: String, // Kullanıcı adı / T.C. Kimlik vb.
    val password: String, // Şifre
    val notes: String = "", // Ekstra notlar
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface KasaDao {
    // === Bank Accounts ===
    @Query("SELECT * FROM bank_accounts ORDER BY bankName ASC")
    fun getAllBankAccounts(): Flow<List<BankAccount>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBankAccount(account: BankAccount)

    @Update
    suspend fun updateBankAccount(account: BankAccount)

    @Delete
    suspend fun deleteBankAccount(account: BankAccount)

    // === Credit Cards ===
    @Query("SELECT * FROM credit_cards ORDER BY cardName ASC")
    fun getAllCreditCards(): Flow<List<CreditCard>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreditCard(card: CreditCard)

    @Update
    suspend fun updateCreditCard(card: CreditCard)

    @Delete
    suspend fun deleteCreditCard(card: CreditCard)

    // === Password Entries ===
    @Query("SELECT * FROM password_entries ORDER BY title ASC")
    fun getAllPasswordEntries(): Flow<List<PasswordEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPasswordEntry(entry: PasswordEntry)

    @Update
    suspend fun updatePasswordEntry(entry: PasswordEntry)

    @Delete
    suspend fun deletePasswordEntry(entry: PasswordEntry)
}

@Database(
    entities = [BankAccount::class, CreditCard::class, PasswordEntry::class],
    version = 1,
    exportSchema = false
)
abstract class KasaDatabase : RoomDatabase() {
    abstract fun kasaDao(): KasaDao
}
