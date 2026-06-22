package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.KasaViewModel

@Composable
fun SecurityGate(
    viewModel: KasaViewModel,
    modifier: Modifier = Modifier
) {
    val isPinSet by viewModel.isPinSet.collectAsState()
    val pinError by viewModel.pinError.collectAsState()

    var enteredPin by remember { mutableStateOf("") }
    var setupFirstStepPin by remember { mutableStateOf<String?>(null) }
    var instructionText by remember(isPinSet, setupFirstStepPin) {
        mutableStateOf(
            if (isPinSet) {
                "Kasayı Açın\n4 Haneli PIN Kodunu Girin"
            } else {
                if (setupFirstStepPin == null) {
                    "Güvenli Kasayı Kurun\n4 Haneli Yeni Bir PIN Belirleyin"
                } else {
                    "PIN Kodunu Onaylayın\nYeni PIN'i Tekrar Girin"
                }
            }
        )
    }

    LaunchedEffect(enteredPin) {
        if (enteredPin.length == 4) {
            if (isPinSet) {
                val success = viewModel.authenticatePin(enteredPin)
                if (!success) {
                    enteredPin = ""
                }
            } else {
                val firstPin = setupFirstStepPin
                if (firstPin == null) {
                    setupFirstStepPin = enteredPin
                    enteredPin = ""
                } else {
                    if (firstPin == enteredPin) {
                        viewModel.setupNewPin(enteredPin)
                    } else {
                        // mismatch
                        setupFirstStepPin = null
                        enteredPin = ""
                        instructionText = "PIN Kodları uyuşmadı!\nYeni bir PIN girmeyi tekrar deneyin."
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        // Safe Header
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPinSet) Icons.Default.Lock else Icons.Default.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "KASA",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = instructionText,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
            )
        }

        // Entering PIN Indicators (Dots)
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(4) { index ->
                val filled = index < enteredPin.length
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(
                            if (filled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                )
            }
        }

        // Error message line
        Box(modifier = Modifier.height(24.dp)) {
            if (pinError != null) {
                Text(
                    text = pinError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Keypad Grid
        Column(
            modifier = Modifier.widthIn(max = 280.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "back")
            )

            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    row.forEach { digit ->
                        if (digit.isEmpty()) {
                            // Empty spacer
                            Spacer(modifier = Modifier.size(64.dp))
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (digit == "back") Color.Transparent
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable {
                                        if (digit == "back") {
                                            if (enteredPin.isNotEmpty()) {
                                                enteredPin = enteredPin.dropLast(1)
                                            }
                                        } else {
                                            if (enteredPin.length < 4) {
                                                enteredPin += digit
                                            }
                                        }
                                    }
                                    .testTag("keypad_$digit"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (digit == "back") {
                                    Icon(
                                        imageVector = Icons.Default.Backspace,
                                        contentDescription = "Sil",
                                        tint = MaterialTheme.colorScheme.onBackground
                                    )
                                } else {
                                    Text(
                                        text = digit,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
