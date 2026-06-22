package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.BankAccount
import com.example.data.CreditCard
import com.example.data.PasswordEntry

@Composable
fun BankAccountDialog(
    account: BankAccount?,
    onDismiss: () -> Unit,
    onSave: (bankName: String, accountName: String, balance: Double, overdraftLimit: Double) -> Unit
) {
    var bankName by remember { mutableStateOf(account?.bankName ?: "") }
    var accountName by remember { mutableStateOf(account?.accountName ?: "") }
    var balanceStr by remember { mutableStateOf(account?.balance?.toString() ?: "") }
    var overdraftLimitStr by remember { mutableStateOf(account?.overdraftLimit?.toString() ?: "") }

    var bankNameError by remember { mutableStateOf(false) }
    var accountNameError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (account == null) "Yeni Hesap Ekle" else "Hesabı Düzenle",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = bankName,
                    onValueChange = {
                        bankName = it
                        bankNameError = false
                    },
                    label = { Text("Banka Adı (örn: Garanti)") },
                    isError = bankNameError,
                    placeholder = { Text("Seçim yapın veya girin") },
                    leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().testTag("bank_name_input"),
                    singleLine = true
                )
                if (bankNameError) {
                    Text("Banka adı zorunludur", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                OutlinedTextField(
                    value = accountName,
                    onValueChange = {
                        accountName = it
                        accountNameError = false
                    },
                    label = { Text("Hesap Tanımı (örn: Maaş, Birikim)") },
                    isError = accountNameError,
                    leadingIcon = { Icon(Icons.Default.Label, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().testTag("account_name_input"),
                    singleLine = true
                )
                if (accountNameError) {
                    Text("Hesap tanımı zorunludur", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                OutlinedTextField(
                    value = balanceStr,
                    onValueChange = { balanceStr = it },
                    label = { Text("Bakiye (₺)") },
                    placeholder = { Text("0.00 veya negatif olabilir") },
                    leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("balance_input"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = overdraftLimitStr,
                    onValueChange = { overdraftLimitStr = it },
                    label = { Text("Eksi Hesap / KMH Limiti (₺)") },
                    placeholder = { Text("0.0") },
                    leadingIcon = { Icon(Icons.Default.TrendingDown, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("overdraft_input"),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (bankName.isBlank()) bankNameError = true
                    if (accountName.isBlank()) accountNameError = true

                    if (!bankNameError && !accountNameError) {
                        val balance = balanceStr.toDoubleOrNull() ?: 0.0
                        val overdraft = overdraftLimitStr.toDoubleOrNull() ?: 0.0
                        onSave(bankName, accountName, balance, overdraft)
                    }
                },
                modifier = Modifier.testTag("save_bank_button")
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

@Composable
fun CreditCardDialog(
    card: CreditCard?,
    onDismiss: () -> Unit,
    onSave: (cardName: String, totalLimit: Double, currentDebt: Double, statementDay: Int, dueDay: Int) -> Unit
) {
    var cardName by remember { mutableStateOf(card?.cardName ?: "") }
    var totalLimitStr by remember { mutableStateOf(card?.totalLimit?.toString() ?: "") }
    var currentDebtStr by remember { mutableStateOf(card?.currentDebt?.toString() ?: "") }
    var statementDayStr by remember { mutableStateOf(card?.statementDay?.toString() ?: "") }
    var dueDayStr by remember { mutableStateOf(card?.dueDay?.toString() ?: "") }

    var cardNameError by remember { mutableStateOf(false) }
    var statementDayError by remember { mutableStateOf(false) }
    var dueDayError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (card == null) "Yeni Kredi Kartı Ekle" else "Kartı Düzenle",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = cardName,
                    onValueChange = {
                        cardName = it
                        cardNameError = false
                    },
                    label = { Text("Kart/Banka Adı (örn: Bonus, Axess)") },
                    isError = cardNameError,
                    leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().testTag("card_name_input"),
                    singleLine = true
                )
                if (cardNameError) {
                    Text("Kart ismi zorunludur", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                OutlinedTextField(
                    value = totalLimitStr,
                    onValueChange = { totalLimitStr = it },
                    label = { Text("Kart Limiti (₺)") },
                    placeholder = { Text("0.0") },
                    leadingIcon = { Icon(Icons.Default.TrendingUp, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("total_limit_input"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = currentDebtStr,
                    onValueChange = { currentDebtStr = it },
                    label = { Text("Güncel Borç (₺)") },
                    placeholder = { Text("0.0") },
                    leadingIcon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("current_debt_input"),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = statementDayStr,
                        onValueChange = {
                            statementDayStr = it
                            statementDayError = false
                        },
                        label = { Text("Hesap Kesim (Gün)") },
                        placeholder = { Text("1-31") },
                        isError = statementDayError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("statement_day_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = dueDayStr,
                        onValueChange = {
                            dueDayStr = it
                            dueDayError = false
                        },
                        label = { Text("Son Ödeme (Gün)") },
                        placeholder = { Text("1-31") },
                        isError = dueDayError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("due_day_input"),
                        singleLine = true
                    )
                }
                if (statementDayError || dueDayError) {
                    Text("Günler 1 ile 31 arasında olmalıdır", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sDay = statementDayStr.toIntOrNull() ?: 0
                    val dDay = dueDayStr.toIntOrNull() ?: 0

                    if (cardName.isBlank()) cardNameError = true
                    if (sDay !in 1..31) statementDayError = true
                    if (dDay !in 1..31) dueDayError = true

                    if (!cardNameError && !statementDayError && !dueDayError) {
                        val limit = totalLimitStr.toDoubleOrNull() ?: 0.0
                        val debt = currentDebtStr.toDoubleOrNull() ?: 0.0
                        onSave(cardName, limit, debt, sDay, dDay)
                    }
                },
                modifier = Modifier.testTag("save_card_button")
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

@Composable
fun PasswordDialog(
    entry: PasswordEntry?,
    onDismiss: () -> Unit,
    onSave: (title: String, username: String, password: String, notes: String) -> Unit
) {
    var title by remember { mutableStateOf(entry?.title ?: "") }
    var username by remember { mutableStateOf(entry?.username ?: "") }
    var password by remember { mutableStateOf(entry?.password ?: "") }
    var notes by remember { mutableStateOf(entry?.notes ?: "") }
    var passwordVisible by remember { mutableStateOf(false) }

    var titleError by remember { mutableStateOf(false) }
    var usernameError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (entry == null) "Yeni Şifre Ekle" else "Şifreyi Düzenle",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = false
                    },
                    label = { Text("Hesap / Platform Adı (örn: Akbank Mobil)") },
                    isError = titleError,
                    leadingIcon = { Icon(Icons.Default.Devices, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().testTag("password_title_input"),
                    singleLine = true
                )
                if (titleError) {
                    Text("Başlık zorunludur", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        usernameError = false
                    },
                    label = { Text("Kullanıcı Adı / T.C. / Müşteri No") },
                    isError = usernameError,
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().testTag("password_username_input"),
                    singleLine = true
                )
                if (usernameError) {
                    Text("Kullanıcı adı/türü zorunludur", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordError = false
                    },
                    label = { Text("Şifre") },
                    isError = passwordError,
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        val icon = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(icon, contentDescription = if (passwordVisible) "Şifreyi Gizle" else "Şifreyi Göster")
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth().testTag("password_value_input"),
                    singleLine = true
                )
                if (passwordError) {
                    Text("Şifre boş bırakılamaz", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Ekstra Notlar (Opsiyonel)") },
                    leadingIcon = { Icon(Icons.Default.Note, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().testTag("password_notes_input"),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) titleError = true
                    if (username.isBlank()) usernameError = true
                    if (password.isBlank()) passwordError = true

                    if (!titleError && !usernameError && !passwordError) {
                        onSave(title, username, password, notes)
                    }
                },
                modifier = Modifier.testTag("save_password_button")
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}
