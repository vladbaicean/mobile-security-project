package be.howest.ms.group15.carrental.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BankCardsDao {

    @Query("SELECT * FROM bank_cards")
    fun getAllBankCards(): Flow<List<BankCardEntity>>

    @Query("SELECT * FROM bank_cards WHERE id = :id")
    suspend fun getBankCardById(id: Int): BankCardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBankCard(bankCard: BankCardEntity)

    @Update
    suspend fun updateBankCard(bankCard: BankCardEntity)

    @Delete
    suspend fun deleteBankCard(bankCard: BankCardEntity)

    @Query("DELETE FROM bank_cards WHERE id = :id")
    suspend fun deleteBankCardById(id: Int)

    @Query("DELETE FROM bank_cards")
    suspend fun clearBankCards()
}
