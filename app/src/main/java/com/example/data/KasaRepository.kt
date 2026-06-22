package com.example.data

import kotlinx.coroutines.flow.Flow

class KasaRepository(private val kasaDao: KasaDao) {

    val allBankAccounts: Flow<List<BankAccount>> = kasaDao.getAllBankAccounts()
    val allCreditCards: Flow<List<CreditCard>> = kasaDao.getAllCreditCards()
    val allPasswordEntries: Flow<List<PasswordEntry>> = kasaDao.getAllPasswordEntries()

    // === Bank Accounts ===
    suspend fun insertBankAccount(account: BankAccount) {
        kasaDao.insertBankAccount(account)
    }

    suspend fun updateBankAccount(account: BankAccount) {
        kasaDao.updateBankAccount(account)
    }

    suspend fun deleteBankAccount(account: BankAccount) {
        kasaDao.deleteBankAccount(account)
    }

    // === Credit Cards ===
    suspend fun insertCreditCard(card: CreditCard) {
        kasaDao.insertCreditCard(card)
    }

    suspend fun updateCreditCard(card: CreditCard) {
        kasaDao.updateCreditCard(card)
    }

    suspend fun deleteCreditCard(card: CreditCard) {
        kasaDao.deleteCreditCard(card)
    }

    // === Password Entries ===
    suspend fun insertPasswordEntry(entry: PasswordEntry) {
        kasaDao.insertPasswordEntry(entry)
    }

    suspend fun updatePasswordEntry(entry: PasswordEntry) {
        kasaDao.updatePasswordEntry(entry)
    }

    suspend fun deletePasswordEntry(entry: PasswordEntry) {
        kasaDao.deletePasswordEntry(entry)
    }
}
