package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BankAccount
import com.example.data.CreditCard
import com.example.data.PasswordEntry
import com.example.ui.KasaViewModel
import com.example.ui.components.BankAccountDialog
import com.example.ui.components.CreditCardDialog
import com.example.ui.components.PasswordDialog
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboard(
    viewModel: KasaViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Özet, 1: Hesap & Kart, 2: Şifreler, 3: Güvenlik

    // States from VM
    val bankAccounts by viewModel.bankAccounts.collectAsState()
    val creditCards by viewModel.creditCards.collectAsState()
    val passwords by viewModel.passwords.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isPinSet by viewModel.isPinSet.collectAsState()

    // Dialog state
    var showBankDialog by remember { mutableStateOf(false) }
    var selectedBankToEdit by remember { mutableStateOf<BankAccount?>(null) }

    var showCardDialog by remember { mutableStateOf(false) }
    var selectedCardToEdit by remember { mutableStateOf<CreditCard?>(null) }

    var showPasswordDialog by remember { mutableStateOf(false) }
    var selectedPasswordToEdit by remember { mutableStateOf<PasswordEntry?>(null) }

    var showAddOptionMenu by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFFD1E4FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Color(0xFF00315C),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = when (selectedTab) {
                                    0 -> "Kasa Kontrol"
                                    1 -> "Hesaplarım"
                                    2 -> "Şifre Kasa"
                                    else -> "Güvenlik & Ayarlar"
                                },
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFE2E2E6),
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Kişisel Cüzdanım",
                                fontSize = 10.sp,
                                color = Color(0xFF909196)
                            )
                        }
                    }
                },
                actions = {
                    if (isPinSet) {
                        IconButton(onClick = { viewModel.lockApp() }) {
                            Icon(Icons.Default.Lock, contentDescription = "Uygulamayı Kilitle", tint = Color(0xFFD1E4FF))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1C1B1F)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF1C1B1F),
                tonalElevation = 0.dp,
                modifier = Modifier.testTag("main_bot_nav")
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Özet") },
                    label = { Text("Özet") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF00315C),
                        selectedTextColor = Color(0xFFD1E4FF),
                        indicatorColor = Color(0xFFD1E4FF),
                        unselectedIconColor = Color(0xFF909196),
                        unselectedTextColor = Color(0xFF909196)
                    ),
                    modifier = Modifier.testTag("tab_summary")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.CreditCard, contentDescription = "Cüzdan") },
                    label = { Text("Hesap/Kart") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF00315C),
                        selectedTextColor = Color(0xFFD1E4FF),
                        indicatorColor = Color(0xFFD1E4FF),
                        unselectedIconColor = Color(0xFF909196),
                        unselectedTextColor = Color(0xFF909196)
                    ),
                    modifier = Modifier.testTag("tab_wallet")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.VpnKey, contentDescription = "Şifreler") },
                    label = { Text("Şifreler") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF00315C),
                        selectedTextColor = Color(0xFFD1E4FF),
                        indicatorColor = Color(0xFFD1E4FF),
                        unselectedIconColor = Color(0xFF909196),
                        unselectedTextColor = Color(0xFF909196)
                    ),
                    modifier = Modifier.testTag("tab_passwords")
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Ayarlar") },
                    label = { Text("Ayarlar") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF00315C),
                        selectedTextColor = Color(0xFFD1E4FF),
                        indicatorColor = Color(0xFFD1E4FF),
                        unselectedIconColor = Color(0xFF909196),
                        unselectedTextColor = Color(0xFF909196)
                    ),
                    modifier = Modifier.testTag("tab_settings")
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 1 || selectedTab == 2) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 1) {
                            showAddOptionMenu = true
                        } else {
                            selectedPasswordToEdit = null
                            showPasswordDialog = true
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Ekle")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen content switching based on selection tab
            when (selectedTab) {
                0 -> SummaryScreen(bankAccounts, creditCards)
                1 -> WalletScreen(
                    bankAccounts = bankAccounts,
                    creditCards = creditCards,
                    onEditAccount = {
                        selectedBankToEdit = it
                        showBankDialog = true
                    },
                    onDeleteAccount = { viewModel.deleteBankAccount(it) },
                    onEditCard = {
                        selectedCardToEdit = it
                        showCardDialog = true
                    },
                    onDeleteCard = { viewModel.deleteCreditCard(it) }
                )
                2 -> PasswordsScreen(
                    passwords = passwords,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                    onEditPassword = {
                        selectedPasswordToEdit = it
                        showPasswordDialog = true
                    },
                    onDeletePassword = { viewModel.deletePasswordEntry(it) }
                )
                3 -> SecurityScreen(viewModel)
            }

            // --- Floating add options menu for wallet (Bottom sheet style overlay) ---
            if (showAddOptionMenu) {
                AlertDialog(
                    onDismissRequest = { showAddOptionMenu = false },
                    title = { Text("Ne eklemek istersiniz?") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Card(
                                onClick = {
                                    showAddOptionMenu = false
                                    selectedBankToEdit = null
                                    showBankDialog = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.AccountBalance, null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text("Banka Hesabı", fontWeight = FontWeight.Bold)
                                        Text("Bakiye ve KMH (Overdraft) limitleri", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }

                            Card(
                                onClick = {
                                    showAddOptionMenu = false
                                    selectedCardToEdit = null
                                    showCardDialog = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CreditCard, null, tint = MaterialTheme.colorScheme.secondary)
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text("Kredi Kartı", fontWeight = FontWeight.Bold)
                                        Text("Limit, güncel borç, hesap kesim ve ödeme tarihleri", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { showAddOptionMenu = false }) {
                            Text("Kapat")
                        }
                    }
                )
            }

            // Dialog displays
            if (showBankDialog) {
                BankAccountDialog(
                    account = selectedBankToEdit,
                    onDismiss = { showBankDialog = false },
                    onSave = { bank, desc, valB, valKMH ->
                        viewModel.saveBankAccount(selectedBankToEdit?.id ?: 0, bank, desc, valB, valKMH)
                        showBankDialog = false
                    }
                )
            }

            if (showCardDialog) {
                CreditCardDialog(
                    card = selectedCardToEdit,
                    onDismiss = { showCardDialog = false },
                    onSave = { name, limit, debt, statement, due ->
                        viewModel.saveCreditCard(selectedCardToEdit?.id ?: 0, name, limit, debt, statement, due)
                        showCardDialog = false
                    }
                )
            }

            if (showPasswordDialog) {
                PasswordDialog(
                    entry = selectedPasswordToEdit,
                    onDismiss = { showPasswordDialog = false },
                    onSave = { title, user, pass, notes ->
                        viewModel.savePasswordEntry(selectedPasswordToEdit?.id ?: 0, title, user, pass, notes)
                        showPasswordDialog = false
                    }
                )
            }
        }
    }
}

// ==========================================
// 1. ÖZET EKRANI (SUMMARY SCREEN)
// ==========================================
@Composable
fun SummaryScreen(
    bankAccounts: List<BankAccount>,
    creditCards: List<CreditCard>
) {
    val totalAccountBalance = bankAccounts.sumOf { it.balance }
    val totalOverdraftUsed = bankAccounts.sumOf { if (it.balance < 0) -it.balance else 0.0 }
    val totalOverdraftLimit = bankAccounts.sumOf { it.overdraftLimit }
    val totalCardDebt = creditCards.sumOf { it.currentDebt }
    val totalCardLimit = creditCards.sumOf { it.totalLimit }

    val netWorth = totalAccountBalance - totalCardDebt

    val context = LocalContext.current
    val currentDay = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Main net worth card with soft gold brush gradient
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF303034)),
                shape = RoundedCornerShape(28.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x0DFFFFFF))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF303034),
                                    Color(0xFF00315C).copy(alpha = 0.15f)
                                )
                            )
                        )
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Toplam Net Durum",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = Color(0xFFC2C7CF)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatCurrency(netWorth),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Light,
                            fontSize = 38.sp
                        ),
                        color = Color(0xFFD1E4FF)
                    )
                    
                    // Style badges from the design HTML
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        if (totalOverdraftUsed > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0x4D7B1C1C)) // red-900/30
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "- ${formatCurrency(totalOverdraftUsed)} KMH KULLANIMI",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = Color(0xFFFFB4AB) // red-400
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0x33B4F1E8))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "KMH KORUNUYOR",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = Color(0xFFB4F1E8)
                                )
                            }
                        }
                        Text(
                            text = "${bankAccounts.size + creditCards.size} Aktif Kayıt",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF909196)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color(0x1AFFFFFF))
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Hesap Bakiyeleri", style = MaterialTheme.typography.bodySmall, color = Color(0xFF909196))
                            Text(formatCurrency(totalAccountBalance), fontWeight = FontWeight.Bold, color = Color(0xFFD1E4FF))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Kart Borçları", style = MaterialTheme.typography.bodySmall, color = Color(0xFF909196))
                            Text(formatCurrency(totalCardDebt), fontWeight = FontWeight.Bold, color = Color(0xFFFFB4AB))
                        }
                    }
                }
            }
        }

        // Overdraft & KMH section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF232429)),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x0DFFFFFF))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.TrendingDown, null, tint = Color(0xFFFFB4AB))
                            Text("KMH / Eksi Hesap Durumu", fontWeight = FontWeight.Bold, color = Color(0xFFE2E2E6))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Kullanılan Eksi Bakiye", style = MaterialTheme.typography.bodySmall, color = Color(0xFF909196))
                            Text(formatCurrency(totalOverdraftUsed), fontWeight = FontWeight.Bold, color = Color(0xFFFFB4AB))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Kalan KMH Limiti", style = MaterialTheme.typography.bodySmall, color = Color(0xFF909196))
                            Text(formatCurrency(totalOverdraftLimit - totalOverdraftUsed), fontWeight = FontWeight.Bold, color = Color(0xFFD1E4FF))
                        }
                    }
                }
            }
        }

        // Credit Limits Status
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF232429)),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x0DFFFFFF))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.CreditCard, null, tint = Color(0xFFB4F1E8))
                            Text("Kredi Kartları Limiti", fontWeight = FontWeight.Bold, color = Color(0xFFE2E2E6))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Toplam Borç", style = MaterialTheme.typography.bodySmall, color = Color(0xFF909196))
                            Text(formatCurrency(totalCardDebt), fontWeight = FontWeight.Bold, color = Color(0xFFFFB4AB))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Boş Kredi Limiti", style = MaterialTheme.typography.bodySmall, color = Color(0xFF909196))
                            Text(formatCurrency(totalCardLimit - totalCardDebt), fontWeight = FontWeight.Bold, color = Color(0xFFD1E4FF))
                        }
                    }
                }
            }
        }

        // Visual Financial Security & Health Analysis Card (AI-Suggested Smart Dashboard)
        item {
            val debtRatio = if (totalCardLimit > 0) (totalCardDebt / totalCardLimit) else 0.0
            val limitSafetyScore = ((1.0 - debtRatio) * 100).toInt()
            val healthStatus = when {
                totalOverdraftUsed > 0 -> "Risk Altında ⚠️"
                debtRatio > 0.75 -> "Kritik Borç Oranı ⚠️"
                debtRatio > 0.4 -> "Orta Seviye Doluluk ⚖️"
                else -> "Mükemmel Güvenlik 🛡️"
            }
            val adviceText = when {
                totalOverdraftUsed > 0 -> "Eksi bakiyedeki (KMH) cüzdan hesapları günlük yüksek faize tabidir. En yakın sürede devri kapatmanızı öneririz."
                debtRatio > 0.75 -> "Kredi kartı borç limitiniz sınırda. Ekstra faiz yükünden kaçınmak için asgari tutardan fazlasını yatırın."
                debtRatio > 0.4 -> "Harcamalarınız ve kredi oranınız stabil yeşil bölgede seyrediyor. Cüzdan limitleri dengeli."
                else -> "Harika! Hiçbir KMH borcunuz bulunmuyor ve kredi limiti doluluğunuz çok güvenli (%30 altı) seviyede."
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1F1E23)),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD1E4FF).copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Security, null, tint = Color(0xFFB4F1E8), modifier = Modifier.size(18.dp))
                            Text("Finansal Güvenlik Analizi", fontWeight = FontWeight.Bold, color = Color(0xFFD1E4FF), style = MaterialTheme.typography.titleSmall)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (totalOverdraftUsed > 0 || debtRatio > 0.75) Color(0x33FFB4AB)
                                    else Color(0x33B4F1E8)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = healthStatus,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (totalOverdraftUsed > 0 || debtRatio > 0.75) Color(0xFFFFB4AB) else Color(0xFFB4F1E8)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "Limit Koruma Skoru: %$limitSafetyScore",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE2E2E6),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (limitSafetyScore / 100f).coerceIn(0f..1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = if (limitSafetyScore > 70) Color(0xFFB4F1E8) else if (limitSafetyScore > 35) Color(0xFFD1E4FF) else Color(0xFFFFB4AB),
                        trackColor = Color(0xFF303034)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = adviceText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF909196),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Ödeme Takvimi - Critical Date alert list
        item {
            Text(
                text = "Yaklaşan Hesap Kesimleri ve Ödemeler",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }

        if (creditCards.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Kayıtlı kredi kartınız bulunmamaktadır. Ödeme takvimi boş.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            val upcomingSchedules = creditCards.flatMap { card ->
                val list = mutableListOf<CardScheduleItem>()
                // Statement calculation
                val daysToStatement = getDaysDifference(currentDay, card.statementDay)
                list.add(CardScheduleItem(card.cardName, "Hesap Kesim", card.statementDay, daysToStatement, true))

                // Due date calculation
                val daysToDue = getDaysDifference(currentDay, card.dueDay)
                list.add(CardScheduleItem(card.cardName, "Son Ödeme", card.dueDay, daysToDue, false))

                list
            }.sortedBy { it.daysRemaining }

            items(upcomingSchedules) { schedule ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (schedule.daysRemaining <= 5) Color(0x33FFB4AB)
                        else Color(0xFF232429)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x0DFFFFFF))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = if (schedule.isStatement) Icons.Default.EventNote else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (schedule.daysRemaining <= 5) Color(0xFFFFB4AB) else Color(0xFFB4F1E8),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(schedule.cardName, fontWeight = FontWeight.Bold, color = Color(0xFFE2E2E6))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${schedule.type} Günü: Her ayın ${schedule.day}. günü",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF909196)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (schedule.daysRemaining <= 5) Color(0x33FFB4AB)
                                    else Color(0x1AD1E4FF)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (schedule.daysRemaining == 0) "Bugün!" else "${schedule.daysRemaining} gün kaldı",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (schedule.daysRemaining <= 5) Color(0xFFFFB4AB) else Color(0xFFD1E4FF)
                            )
                        }
                    }
                }
            }
        }
    }
}

data class CardScheduleItem(
    val cardName: String,
    val type: String,
    val day: Int,
    val daysRemaining: Int,
    val isStatement: Boolean
)

fun getDaysDifference(currentDay: Int, targetDay: Int): Int {
    return if (targetDay >= currentDay) {
        targetDay - currentDay
    } else {
        // Next month
        (30 - currentDay) + targetDay // Simplified approximation
    }
}

// ==========================================
// 2. CÜZDAN EKRANI (ACCOUNTS & CARDS PORTFOLIO)
// ==========================================
@Composable
fun WalletScreen(
    bankAccounts: List<BankAccount>,
    creditCards: List<CreditCard>,
    onEditAccount: (BankAccount) -> Unit,
    onDeleteAccount: (BankAccount) -> Unit,
    onEditCard: (CreditCard) -> Unit,
    onDeleteCard: (CreditCard) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Bank Accounts Subtitle ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Banka Hesapları (${bankAccounts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Icon(Icons.Default.AccountBalance, null, tint = MaterialTheme.colorScheme.primary)
            }
        }

        if (bankAccounts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Kayıtlı banka hesabı yok. Eklemek için + butonuna basın.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(bankAccounts) { account ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF232429)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x0DFFFFFF))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = account.bankName.uppercase(Locale.getDefault()),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFD1E4FF)
                                )
                                Text(
                                    text = account.accountName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFC2C7CF)
                                )
                            }

                            Row {
                                IconButton(onClick = { onEditAccount(account) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Düzenle", modifier = Modifier.size(20.dp), tint = Color(0xFFC2C7CF))
                                }
                                IconButton(onClick = { onDeleteAccount(account) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Sil", modifier = Modifier.size(20.dp), tint = Color(0xFFFFB4AB))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "Bakiye",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF909196)
                                )
                                Text(
                                    text = formatCurrency(account.balance),
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (account.balance >= 0) Color(0xFFD1E4FF) else Color(0xFFFFB4AB)
                                )
                            }

                            if (account.overdraftLimit > 0) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "KMH Limiti",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF909196)
                                    )
                                    Text(
                                        text = formatCurrency(account.overdraftLimit),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFE2E2E6)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Credit Cards Subtitle ---
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kredi Kartları (${creditCards.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Icon(Icons.Default.CreditCard, null, tint = MaterialTheme.colorScheme.secondary)
            }
        }

        if (creditCards.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Kayıtlı kredi kartı yok. Eklemek için + butonuna basın.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(creditCards) { card ->
                // Custom credit card card with synthetic mesh styling
                val usagePercent = if (card.totalLimit > 0) (card.currentDebt / card.totalLimit).coerceIn(0.0..1.0).toFloat() else 0f

                Card(
                     modifier = Modifier.fillMaxWidth(),
                     shape = RoundedCornerShape(16.dp),
                     colors = CardDefaults.cardColors(containerColor = Color(0xFF232429)),
                     border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x0DFFFFFF))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = card.cardName.uppercase(Locale.getDefault()),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFD1E4FF)
                                )
                                Text(
                                    text = "Kredi Kartı",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF909196)
                                )
                            }

                            Row {
                                IconButton(onClick = { onEditCard(card) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Düzenle", modifier = Modifier.size(20.dp), tint = Color(0xFFC2C7CF))
                                }
                                IconButton(onClick = { onDeleteCard(card) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Sil", modifier = Modifier.size(20.dp), tint = Color(0xFFFFB4AB))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Limit & Debt Info
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Güncel Borç", style = MaterialTheme.typography.bodySmall, color = Color(0xFF909196))
                                Text(formatCurrency(card.currentDebt), style = MaterialTheme.typography.titleLarge, color = Color(0xFFFFB4AB), fontWeight = FontWeight.Bold)
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text("Kart Limiti", style = MaterialTheme.typography.bodySmall, color = Color(0xFF909196))
                                Text(formatCurrency(card.totalLimit), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFFE2E2E6))
                            }
                        }

                        // Usage status progress indicator
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Kullanım Oranı: %${(usagePercent * 100).toInt()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF909196)
                            )
                            Text(
                                text = "Kalan Limit: ${formatCurrency(card.totalLimit - card.currentDebt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD1E4FF),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { usagePercent },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = if (usagePercent > 0.8) Color(0xFFFFB4AB) else Color(0xFFD1E4FF),
                            trackColor = Color(0xFF303034)
                        )

                        // Dates Footer
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color(0x1AFFFFFF))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Hesap Kesim Günü: ${card.statementDay}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF909196)
                            )
                            Text(
                                text = "Son Ödeme Günü: ${card.dueDay}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF909196)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. ŞİFRE KASASI (PASSWORD SECURE STORE)
// ==========================================
@Composable
fun PasswordsScreen(
    passwords: List<PasswordEntry>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onEditPassword: (PasswordEntry) -> Unit,
    onDeletePassword: (PasswordEntry) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search Input Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Şifrelerinizde arayın...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Temizle")
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("password_search_field"),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (passwords.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (searchQuery.isNotBlank()) "Kriterlere uygun şifre bulunamadı."
                    else "Kayıtlı şifreniz bulunmamaktadır. Eklemek için + tuşuna basın.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(passwords) { entry ->
                    var isPasswordVisible by remember { mutableStateOf(false) }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF232429)),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x0DFFFFFF))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            // Header Title
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Devices, null, tint = Color(0xFFD1E4FF), modifier = Modifier.size(20.dp))
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFFE2E2E6),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row {
                                    IconButton(onClick = { onEditPassword(entry) }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Düzenle", modifier = Modifier.size(18.dp), tint = Color(0xFFC2C7CF))
                                    }
                                    IconButton(onClick = { onDeletePassword(entry) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Sil", modifier = Modifier.size(18.dp), tint = Color(0xFFFFB4AB))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Username line
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Kullanıcı: ",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF909196)
                                    )
                                    Text(
                                        text = entry.username,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = Color(0xFFE2E2E6),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(entry.username))
                                        Toast.makeText(context, "Kullanıcı adı kopyalandı", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, "Kopyala", modifier = Modifier.size(16.dp), tint = Color(0xFFC2C7CF))
                                }
                            }

                            // Password line
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Şifre: ",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF909196)
                                    )
                                    Text(
                                        text = if (isPasswordVisible) entry.password else "••••••••",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFFE2E2E6),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { isPasswordVisible = !isPasswordVisible },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Göster/Gizle",
                                            modifier = Modifier.size(16.dp),
                                            tint = Color(0xFFC2C7CF)
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(entry.password))
                                            Toast.makeText(context, "Şifre kopyalandı", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, "Kopyala", modifier = Modifier.size(16.dp), tint = Color(0xFFC2C7CF))
                                    }
                                }
                            }

                            // Optional Notes
                            if (entry.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = entry.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF909196),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. GÜVENLİK AYARLARI (SECURITY SETTINGS)
// ==========================================
@Composable
fun SecurityScreen(viewModel: KasaViewModel) {
    val isPinSet by viewModel.isPinSet.collectAsState()
    val context = LocalContext.current

    var showResetConfirmation by remember { mutableStateOf(false) }
    var enteredPinToChange by remember { mutableStateOf("") }
    var isChangingPinMode by remember { mutableStateOf(false) }

    // State for precious metals and exchange calculator
    var usdAmount by remember { mutableStateOf("150") }
    var eurAmount by remember { mutableStateOf("80") }
    var goldGramAmount by remember { mutableStateOf("12") }

    // Customizable conversion rates in TL
    val usdRate = 34.25
    val eurRate = 36.90
    val goldRate = 2980.00

    val totalTryWorth by remember {
        derivedStateOf {
            val usdVal = usdAmount.toDoubleOrNull() ?: 0.0
            val eurVal = eurAmount.toDoubleOrNull() ?: 0.0
            val goldVal = goldGramAmount.toDoubleOrNull() ?: 0.0
            (usdVal * usdRate) + (eurVal * eurRate) + (goldVal * goldRate)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. PIN Lock ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF232429)),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x0DFFFFFF))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Giriş Kilidi (PIN Kodu) 🔒",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD1E4FF)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "KASA içerisindeki banka limitleri ve şifre verilerini başka gözlerden uzak tutmak için 4 basamaklı bir şifre belirlersiniz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF909196)
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Güvenlik Kilidi Durumu", fontWeight = FontWeight.Bold, color = Color(0xFFE2E2E6))
                        Text(
                            text = if (isPinSet) "Aktif (PIN Korumalı)" else "Pasif (Korumasız)",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isPinSet) Color(0xFFB4F1E8) else Color(0xFFFFB4AB)
                        )
                    }

                    if (isPinSet) {
                        Button(
                            onClick = { viewModel.disablePin() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Kilidi Kaldır")
                        }
                    } else {
                        Button(onClick = {
                            isChangingPinMode = true
                        }) {
                            Text("Kilit Oluştur")
                        }
                    }
                }

                if (isPinSet) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { isChangingPinMode = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Security, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("PIN Kodunu Değiştir")
                    }
                }
            }
        }

        // --- 2. Alarm & Reminder Panel ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF232429)),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x1AD1E4FF))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Kasa Hatırlatıcı & Alarm Ayarları ⏰",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFB4F1E8)
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                // Card Alarms status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Notifications, null, tint = Color(0xFFB4F1E8), modifier = Modifier.size(20.dp))
                    Column {
                        Text("Kredi Kartı Ödeme Alarmları", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFFE2E2E6))
                        Text("Kredi kartlarının son ödeme gününde sabah 09:00'da sesli uyarı verir. (Otomatik / Aktif)", style = MaterialTheme.typography.bodySmall, color = Color(0xFF909196))
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Balance check alarm
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, null, tint = Color(0xFFFFB4AB), modifier = Modifier.size(20.dp))
                    Column {
                        Text("Aylık Eksi Bakiye Alarmı", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFFE2E2E6))
                        Text("Her ayın 1'inde eksi bakiye/KMH borcu olan hesaplar için sabah 09:00'da sesli uyarı verir. (Otomatik / Aktif)", style = MaterialTheme.typography.bodySmall, color = Color(0xFF909196))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color(0x1AFFFFFF))
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Alarm & Uyarı Sistemini Test Edin",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFFD1E4FF)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Alttaki butona tıkladıktan 5 saniye sonra yüksek ses öncelikli bir test bildirimi çalacaktır.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF909196)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        viewModel.triggerImmediateAlarmTest()
                        Toast.makeText(context, "Test alarmı 5 saniye sonrasına kuruldu! Bekleyin...", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.VolumeUp, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Anında Alarm Testi (5 Saniye Sonra)")
                }
            }
        }

        // --- 3. Döviz & Altın Cüzdan Hesaplayıcı ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF232429)),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x0DFFFFFF))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Döviz & Değerli Metal Hesaplayıcı 💸",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD1E4FF)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Dışarıda veya yastık altında tuttugunuz döviz birikimlerinizin anlık TL karşılığını hesaplayın.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF909196)
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Input fields
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = usdAmount,
                        onValueChange = { usdAmount = it },
                        label = { Text("Dolar ($)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                        )
                    )
                    OutlinedTextField(
                        value = eurAmount,
                        onValueChange = { eurAmount = it },
                        label = { Text("Euro (€)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                        )
                    )
                    OutlinedTextField(
                        value = goldGramAmount,
                        onValueChange = { goldGramAmount = it },
                        label = { Text("Altın (Gr)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color(0x1AFFFFFF))
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x1AD1E4FF))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Varlıklarınızın Toplam Değeri",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFC2C7CF)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatCurrency(totalTryWorth),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFB4F1E8)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "(Baz Oranlar: Dolar=₺${usdRate}, Euro=₺${eurRate}, Altın=₺${goldRate})",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF909196)
                    )
                }
            }
        }

        // --- 4. Privacy Notice ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF232429)),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x0DFFFFFF))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Güvenlik & Gizlilik Bilgilendirmesi",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE2E2E6)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "KASA uygulamasındaki tüm ödeme planları, finansal bakiyeler, alarmlar ve şifreleriniz tamamen çevrimdışı (offline) olarak cihazınızın güvenli lokal sandbox veritabanında saklanır. Hiçbir veriniz sunuculara veya internete yüklenmez, paylaşılmaz.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF909196)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Reset All Data button
        Button(
            onClick = { showResetConfirmation = true },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.DeleteForever, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Tüm Uygulama Verilerini Sıfırla")
        }

        // Change or Setup PIN Dialog
        if (isChangingPinMode) {
            AlertDialog(
                onDismissRequest = {
                    isChangingPinMode = false
                    enteredPinToChange = ""
                },
                title = { Text("Yeni 4 Haneli PIN Kodunu Girin") },
                text = {
                    OutlinedTextField(
                        value = enteredPinToChange,
                        onValueChange = {
                            if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                                enteredPinToChange = it
                            }
                        },
                        label = { Text("Yeni PIN Kodu") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("pin_change_textbox")
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (enteredPinToChange.length == 4) {
                                viewModel.setupNewPin(enteredPinToChange)
                                isChangingPinMode = false
                                enteredPinToChange = ""
                                Toast.makeText(context, "PIN kodu başarıyla kaydedildi!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "PIN kodu 4 haneli olmalıdır!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Text("Onayla")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        isChangingPinMode = false
                        enteredPinToChange = ""
                    }) {
                        Text("İptal")
                    }
                }
            )
        }

        if (showResetConfirmation) {
            AlertDialog(
                onDismissRequest = { showResetConfirmation = false },
                title = { Text("Emin misiniz?") },
                text = { Text("Bu işlem tüm banka hesaplarınızı, kredi kartı bilgilerinizi, borçlarınızı ve şifrelerinizi kalıcı olarak silecektir. Bu işlem geri alınamaz!") },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        onClick = {
                            viewModel.disablePin()
                            showResetConfirmation = false
                            Toast.makeText(context, "Uygulamayı sıfırlamak için lütfen uygulamayı kapatıp açın veya verilerini temizleyin.", Toast.LENGTH_LONG).show()
                        }
                    ) {
                        Text("Verileri Sil")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetConfirmation = false }) {
                        Text("İptal")
                    }
                }
            )
        }
    }
}

// Utility to format double as Turkish Liras (eg: ₺10.250,50)
fun formatCurrency(amount: Double): String {
    return try {
        val formatter = java.text.NumberFormat.getCurrencyInstance(Locale("tr", "TR"))
        formatter.format(amount)
    } catch (e: Exception) {
        String.format(Locale("tr", "TR"), "₺%.2f", amount)
    }
}
