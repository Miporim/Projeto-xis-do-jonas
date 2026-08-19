package xis.jonas.projeto.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xis.jonas.projeto.data.*
import xis.jonas.projeto.ui.*
import xis.jonas.projeto.ui.components.*

@Composable
fun StocksScreen(
    stocks: List<Stock>,
    onAdd: (String) -> Unit,
    onDelete: (String) -> Unit,
    onOpen: (String) -> Unit,
    onLogout: () -> Unit
) {
    var creating by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf<Stock?>(null) }
    var viewingAlerts by remember { mutableStateOf<Stock?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(54.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Meus Estoques",
                color = AppText,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Sair",
                color = Danger,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable { onLogout() }
                    .padding(8.dp)
            )
        }

        Text(
            text = if (stocks.isEmpty()) "Nenhum estoque criado ainda"
            else "${stocks.size} estoque${if (stocks.size == 1) "" else "s"}",
            color = Muted,
            modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
        )

        OutlineAction("＋  Novo estoque") {
            creating = true
        }

        if (stocks.isEmpty()) {
            EmptyState("📦", "Crie seu primeiro estoque para começar")
        } else {
            LazyColumn(
                modifier = Modifier.padding(top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(stocks, key = { it.id }) { stock ->
                    val hasAlert = stock.products.any { it.status() != StockStatus.OK }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Border, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onOpen(stock.id) }
                            ) {
                                Text(
                                    text = stock.name,
                                    color = AppText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${stock.products.size} itens",
                                    color = Muted,
                                    fontSize = 12.sp
                                )
                            }

                            if (hasAlert) {
                                val alertColor = if (stock.products.any { it.status() == StockStatus.CRITICAL }) {
                                    Danger
                                } else {
                                    Warning
                                }
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(alertColor.copy(alpha = 0.15f))
                                        .clickable { viewingAlerts = stock },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "!",
                                        color = alertColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
                            }

                            Text(
                                text = "×",
                                color = Muted,
                                fontSize = 25.sp,
                                modifier = Modifier
                                    .padding(start = 14.dp)
                                    .clickable { removing = stock }
                            )
                        }
                    }
                }
            }
        }
    }

    if (creating) {
        NameDialog(
            dismiss = { creating = false },
            save = {
                onAdd(it)
                creating = false
            }
        )
    }

    viewingAlerts?.let { stock ->
        AlertsDialog(
            stock = stock,
            onDismiss = { viewingAlerts = null }
        )
    }

    removing?.let { stock ->
        ConfirmDialog(
            title = "Remover estoque?",
            message = "\"${stock.name}\" e todos os seus itens serão removidos.",
            action = "Remover",
            color = Danger,
            onDismiss = { removing = null },
            onConfirm = {
                onDelete(stock.id)
                removing = null
            }
        )
    }
}

@Composable
private fun NameDialog(
    dismiss: () -> Unit,
    save: (String) -> Unit
) {
    var value by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = dismiss,
        containerColor = Surface,
        title = { Text("Novo estoque", color = AppText) },
        text = {
            AppField(
                label = "NOME DO ESTOQUE",
                placeholder = "Ex: Lanchonete Central",
                value = value,
                onValueChange = { value = it }
            )
        },
        dismissButton = {
            TextButton(onClick = dismiss) {
                Text("Cancelar", color = Muted)
            }
        },
        confirmButton = {
            Button(
                onClick = { if (value.isNotBlank()) save(value.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = Orange)
            ) {
                Text("Criar")
            }
        }
    )
}

@Composable
private fun AlertsDialog(
    stock: Stock,
    onDismiss: () -> Unit
) {
    val alerts = stock.products.filter { it.status() != StockStatus.OK }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface,
        title = { Text("Avisos - ${stock.name}", color = AppText) },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(alerts) { product ->
                    val status = product.status()
                    val color = if (status == StockStatus.CRITICAL) Danger else Warning
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color)
                        )
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(product.name, color = AppText, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Restam apenas ${product.qty} unidades",
                                color = Muted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar", color = Orange)
            }
        }
    )
}
