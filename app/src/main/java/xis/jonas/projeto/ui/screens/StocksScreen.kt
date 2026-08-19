package xis.jonas.projeto.ui.screens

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
    onOpen: (String) -> Unit
) {
    var creating by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf<Stock?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(54.dp))

        Text(
            text = "Meus Estoques",
            color = AppText,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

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
                                Text("●", color = alertColor)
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
