package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.KasaApplication
import com.example.data.BankAccount
import com.example.data.CreditCard
import com.example.data.KasaRepository
import com.example.data.PasswordEntry
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class KasaViewModel(
    application: Application,
    private val repository: KasaRepository
) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("kasa_security_prefs", Context.MODE_PRIVATE)

    fun triggerImmediateAlarmTest() {
        com.example.receiver.KasaAlarmScheduler.scheduleTestAlarm(getApplication())
    }

    // === Security State ===
    private val _isPinSet = MutableStateFlow(prefs.contains("master_pin"))
    val isPinSet: StateFlow<Boolean> = _isPinSet.asStateFlow()

    private val _isUnlocked = MutableStateFlow(!prefs.contains("master_pin")) // Unlocked if no PIN set
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _pinError = MutableStateFlow<String?>(null)
    val pinError: StateFlow<String?> = _pinError.asStateFlow()

    // === Search State for Passwords ===
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // === Bank Accounts Flow ===
    val bankAccounts: StateFlow<List<BankAccount>> = repository.allBankAccounts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // === Credit Cards Flow ===
    val creditCards: StateFlow<List<CreditCard>> = repository.allCreditCards
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // === Password Entries (Filtered by Search Query) ===
    val passwords: StateFlow<List<PasswordEntry>> = combine(
        repository.allPasswordEntries,
        _searchQuery
    ) { entries, query ->
        if (query.isBlank()) {
            entries
        } else {
            entries.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.username.contains(query, ignoreCase = true) ||
                        it.notes.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            combine(bankAccounts, creditCards) { accounts, cards ->
                Pair(accounts, cards)
            }.collectLatest { (accounts, cards) ->
                com.example.receiver.KasaAlarmScheduler.scheduleAlerts(getApplication(), accounts, cards)
            }
        }
    }

    // === Security Operations ===
    fun authenticatePin(pin: String): Boolean {
        val savedPin = prefs.getString("master_pin", "") ?: ""
        return if (pin == savedPin) {
            _isUnlocked.value = true
            _pinError.value = null
            true
        } else {
            _pinError.value = "Hatalı PIN Kodu! Tekrar deneyin."
            false
        }
    }

    fun setupNewPin(pin: String) {
        if (pin.length == 4) {
            prefs.edit().putString("master_pin", pin).apply()
            _isPinSet.value = true
            _isUnlocked.value = true
            _pinError.value = null
        }
    }

    fun disablePin() {
        prefs.edit().remove("master_pin").apply()
        _isPinSet.value = false
        _isUnlocked.value = true
        _pinError.value = null
    }

    fun lockApp() {
        if (_isPinSet.value) {
            _isUnlocked.value = false
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // === Bank Account Operations ===
    fun saveBankAccount(id: Int = 0, bankName: String, accountName: String, balance: Double, overdraftLimit: Double) {
        viewModelScope.launch {
            val account = BankAccount(
                id = id,
                bankName = bankName,
                accountName = accountName,
                balance = balance,
                overdraftLimit = overdraftLimit,
                updatedAt = System.currentTimeMillis()
            )
            if (id == 0) {
                repository.insertBankAccount(account)
            } else {
                repository.updateBankAccount(account)
            }
        }
    }

    fun deleteBankAccount(account: BankAccount) {
        viewModelScope.launch {
            repository.deleteBankAccount(account)
        }
    }

    // === Credit Card Operations ===
    fun saveCreditCard(id: Int = 0, cardName: String, totalLimit: Double, currentDebt: Double, statementDay: Int, dueDay: Int) {
        viewModelScope.launch {
            val card = CreditCard(
                id = id,
                cardName = cardName,
                totalLimit = totalLimit,
                currentDebt = currentDebt,
                statementDay = statementDay,
                dueDay = dueDay,
                updatedAt = System.currentTimeMillis()
            )
            if (id == 0) {
                repository.insertCreditCard(card)
            } else {
                repository.updateCreditCard(card)
            }
        }
    }

    fun deleteCreditCard(card: CreditCard) {
        viewModelScope.launch {
            repository.deleteCreditCard(card)
        }
    }

    // === Password Operations ===
    fun savePasswordEntry(id: Int = 0, title: String, username: String, password: String, notes: String = "") {
        viewModelScope.launch {
            val entry = PasswordEntry(
                id = id,
                title = title,
                username = username,
                password = password,
                notes = notes,
                updatedAt = System.currentTimeMillis()
            )
            if (id == 0) {
                repository.insertPasswordEntry(entry)
            } else {
                repository.updatePasswordEntry(entry)
            }
        }
    }

    fun deletePasswordEntry(entry: PasswordEntry) {
        viewModelScope.launch {
            repository.deletePasswordEntry(entry)
        }
    }
}

// Custom ViewModel Factory
class KasaViewModelFactory(
    private val application: Application,
    private val repository: KasaRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(KasaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return KasaViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
