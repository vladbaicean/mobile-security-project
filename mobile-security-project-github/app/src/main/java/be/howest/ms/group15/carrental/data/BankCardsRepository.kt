package be.howest.ms.group15.carrental.data

import be.howest.ms.group15.carrental.data.local.BankCardEntity
import be.howest.ms.group15.carrental.data.local.BankCardsDao
import kotlinx.coroutines.flow.Flow
import be.howest.ms.group15.carrental.security.WeakBankCardEncryption

class BankCardsRepository(
    private val bankCardsDao: BankCardsDao,
) {
    fun getAllBankCards(): Flow<List<BankCardEntity>> =
        bankCardsDao.getAllBankCards()

    suspend fun getBankCardById(id: Int): BankCardEntity {
        val bankCard: BankCardEntity? = bankCardsDao.getBankCardById(id)
        return decryptBankCard(bankCard ?: throw Exception("Bank card not found"))
        //return decryptBankCard( if (bankCard != null) bankCard else throw Exception("Bank card not found"))

    }

    suspend fun insertBankCard(bankCard: BankCardEntity) =
        bankCardsDao.insertBankCard(encryptBankCard(bankCard))

    suspend fun updateBankCard(bankCard: BankCardEntity) =
        bankCardsDao.updateBankCard(bankCard)

    suspend fun deleteBankCard(bankCard: BankCardEntity) =
        bankCardsDao.deleteBankCard(bankCard)

    suspend fun deleteBankCardById(id: Int) =
        bankCardsDao.deleteBankCardById(id)

    suspend fun clearBankCards() =
        bankCardsDao.clearBankCards()

    private fun encryptBankCard(bankCard: BankCardEntity): BankCardEntity{
        return  BankCardEntity(
            id=bankCard.id,
            cardNumber = WeakBankCardEncryption.encrypt(bankCard.cardNumber),
            cvv = WeakBankCardEncryption.encrypt(bankCard.cvv),
            expirationDate = WeakBankCardEncryption.encrypt(bankCard.expirationDate)
        )
    }

    private fun decryptBankCard(bankCard: BankCardEntity): BankCardEntity{
        return  BankCardEntity(
            id=bankCard.id,
            cardNumber = WeakBankCardEncryption.decrypt(bankCard.cardNumber),
            cvv = WeakBankCardEncryption.decrypt(bankCard.cvv),
            expirationDate = WeakBankCardEncryption.decrypt(bankCard.expirationDate)
        )
    }
}
