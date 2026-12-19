package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionEntity
import com.example.data.model.CoinCatalog
import com.example.data.model.CoinPack
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.JadeTeal
import com.example.ui.theme.SaffronGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WalletScreen(
    coinBalance: Int,
    transactions: List<TransactionEntity>,
    onPurchasePack: (CoinPack) -> Unit
) {
    var pendingPack by remember { mutableStateOf<CoinPack?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        item {
            Text(
                text = "Coin Wallet",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Recharge coins for per-minute video calls",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Balance Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF472145), Color(0xFF2B173B), Color(0xFF4B2B0D))
                            )
                        )
                        .padding(22.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = SaffronGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Available Balance",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$coinBalance",
                                style = MaterialTheme.typography.displayLarge,
                                color = SaffronGold
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Coins",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Approx. ${coinBalance / 10} minutes of video calling at 10 coins/min",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }

        // Sandbox Billing Notice
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = SaffronGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Sandbox Test Billing: Purchases add coins locally to preview the in-app purchase flow. Connect Google Play Billing for real charges.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        item {
            Text(
                text = "Video Call Coin Packs",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        // Packs 2x2 grid rows
        val rows = CoinCatalog.packs.chunked(2)
        items(rows) { rowPacks ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                rowPacks.forEach { pack ->
                    CoinPackCard(
                        pack = pack,
                        onClick = { pendingPack = pack },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Text(
                text = "Transaction History",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        if (transactions.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No transactions yet",
                    subtitle = "Your coin purchases and video call charges will appear here.",
                    icon = Icons.Rounded.ReceiptLong
                )
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                TransactionRow(tx)
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (pendingPack != null) {
        val pack = pendingPack!!
        AlertDialog(
            onDismissRequest = { pendingPack = null },
            title = { Text("Confirm Sandbox Purchase") },
            text = {
                Column {
                    Text(
                        text = "${pack.title}: ${pack.totalCoins} coins for ${pack.priceLabel}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (pack.bonusCoins > 0) {
                        Text(
                            text = "Includes ${pack.bonusCoins} bonus coins (${pack.estimatedMinutes}).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = JadeTeal
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        text = "No real payment will be charged in Sandbox Test Mode.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPurchasePack(pack)
                        pendingPack = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronGold, contentColor = Color(0xFF2B1A00)),
                    modifier = Modifier.testTag("confirm_purchase_button")
                ) {
                    Text("Buy • ${pack.priceLabel}", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPack = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CoinPackCard(
    pack: CoinPack,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = if (pack.badge != null) 1.5.dp else 1.dp,
            color = if (pack.badge != null) SaffronGold.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.testTag("coin_pack_${pack.id}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(14.dp)
        ) {
            if (pack.badge != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SaffronGold.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = pack.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = SaffronGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(20.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = null,
                tint = SaffronGold,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${pack.totalCoins}",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = if (pack.bonusCoins > 0) "${pack.coins} + ${pack.bonusCoins} bonus" else "coins",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = pack.estimatedMinutes,
                style = MaterialTheme.typography.labelSmall,
                color = JadeTeal
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 9.dp)) {
                    Text(
                        text = pack.priceLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(tx: TransactionEntity) {
    val isCredit = tx.amountCoins > 0
    val dateLabel = remember(tx.timestamp) {
        SimpleDateFormat("dd MMM, h:mm a", Locale.getDefault()).format(Date(tx.timestamp))
    }
    val icon = when (tx.type) {
        "VIDEO_CALL" -> Icons.Rounded.Videocam
        "BONUS" -> Icons.Rounded.CardGiftcard
        else -> Icons.Rounded.MonetizationOn
    }
    val tint = if (isCredit) JadeTeal else MaterialTheme.colorScheme.primary

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = tint.copy(alpha = 0.16f),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(tx.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                Text(
                    text = "${tx.subtitle} • $dateLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isCredit) "+${tx.amountCoins}" else "${tx.amountCoins}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isCredit) JadeTeal else MaterialTheme.colorScheme.error
            )
        }
    }
}
