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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xis.jonas.projeto.data.*
import xis.jonas.projeto.ui.*
import xis.jonas.projeto.ui.components.*

@Composable
fun InventoryScreen(
    stock: Stock,
    onBack: () -> Unit,
    onChange: (Stock) -> Unit
) {
    var search by rememberSaveable(stock.id) { mutableStateOf("") }
    var selectedStatus by rememberSaveable { mutableStateOf<StockStatus?>(null) }
    var edit by remember { mutableStateOf<Product?>(null) }
    var add by remember { mutableStateOf(false) }
    var remove by remember { mutableStateOf<Product?>(null) }

    val products = stock.products.filter {
        val matchesSearch = it.name.contains(search, true) || it.tag.contains(search, true)
        val matchesFilter = selectedStatus == null || it.status() == selectedStatus
        matchesSearch && matchesFilter
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp, 48.dp, 16.dp, 0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹",
                color = AppText,
                fontSize = 36.sp,
                modifier = Modifier.clickable { onBack() }
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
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
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Buscar por nome ou tag...", color = Muted) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = AppText,
                unfocusedTextColor = AppText,
                focusedContainerColor = Surface2,
                unfocusedContainerColor = Surface2,
                focusedBorderColor = Orange,
                unfocusedBorderColor = Border
            )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                label = "Todos",
                selected = selectedStatus == null,
                onClick = { selectedStatus = null },
                color = Orange
            )
            FilterChip(
                label = "Aviso",
                selected = selectedStatus == StockStatus.WARNING,
                onClick = { selectedStatus = StockStatus.WARNING },
                color = Warning
            )
            FilterChip(
                label = "Crítico",
                selected = selectedStatus == StockStatus.CRITICAL,
                onClick = { selectedStatus = StockStatus.CRITICAL },
                color = Danger
            )
        }

        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            OutlineAction("＋  Adicionar produto") {
                add = true
            }
        }

        if (products.isEmpty()) {
            EmptyState(
                icon = "📦",
                message = if (search.isBlank()) "Nenhum produto cadastrado" else "Nenhum resultado"
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(products, key = { it.id }) { p ->
                    ProductCard(
                        p = p,
                        adjust = { delta ->
                            onChange(
                                stock.copy(
                                    products = stock.products.map {
                                        if (it.id == p.id) it.copy(qty = (it.qty + delta).coerceAtLeast(0))
                                        else it
                                    }
                                )
                            )
                        },
                        onEdit = { edit = p },
                        onDelete = { remove = p }
                    )
                }
            }
        }
    }

    if (add) {
        ProductDialog(
            initial = null,
            dismiss = { add = false },
            save = {
                onChange(stock.copy(products = stock.products + it))
                add = false
            }
        )
    }

    edit?.let { p ->
        ProductDialog(
            initial = p,
            dismiss = { edit = null },
            save = { updated ->
                onChange(
                    stock.copy(
                        products = stock.products.map {
                            if (it.id == updated.id) updated else it
                        }
                    )
                )
                edit = null
            }
        )
    }

    remove?.let { p ->
        ConfirmDialog(
            title = "Remover produto?",
            message = "\"${p.name}\" será removido permanentemente.",
            action = "Remover",
            color = Danger,
            onDismiss = { remove = null },
            onConfirm = {
                onChange(stock.copy(products = stock.products.filterNot { it.id == p.id }))
                remove = null
            }
        )
    }
}

@Composable
private fun ProductCard(
    p: Product,
    adjust: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val state = p.status()
    val color = when (state) {
        StockStatus.CRITICAL -> Danger
        StockStatus.WARNING -> Warning
        else -> Muted
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (state == StockStatus.OK) Border else color.copy(.35f),
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = p.name,
                        color = AppText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = p.tag,
                        color = Color(0xFFA5B4FC),
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = "✎",
                    color = Muted,
                    modifier = Modifier.clickable { onEdit() }
                )
                Text(
                    text = "×",
                    color = Danger,
                    modifier = Modifier
                        .padding(start = 16.dp)
                        .clickable { onDelete() }
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (state) {
                        StockStatus.OK -> "Em estoque"
                        StockStatus.WARNING -> "Estoque baixo"
                        StockStatus.CRITICAL -> "Em falta"
                    },
                    color = color,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                SmallButton("−", Danger) { adjust(-1) }
                Text(
                    text = p.qty.toString(),
                    color = color,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(42.dp),
                    textAlign = TextAlign.Center
                )
                SmallButton("+", Success) { adjust(1) }
            }
        }
    }
}

@Composable
private fun ProductDialog(
    initial: Product?,
    dismiss: () -> Unit,
    save: (Product) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var tag by remember { mutableStateOf(initial?.tag ?: "") }
    var qty by remember { mutableStateOf(initial?.qty ?: 1) }
    var warning by remember { mutableStateOf(initial?.warning ?: 5) }
    var critical by remember { mutableStateOf(initial?.critical ?: 2) }

    AlertDialog(
        onDismissRequest = dismiss,
        containerColor = Surface,
        title = {
            Text(
                text = if (initial == null) "Novo produto" else "Editar produto",
                color = AppText
            )
        },
        text = {
            Column {
                AppField("NOME", "Ex: Refrigerante", name, { name = it })
                AppField("TAG", "Ex: bebidas", tag, { tag = it })
                NumberField("Quantidade", qty) { qty = it }
                NumberField("Alerta amarelo", warning) { warning = it }
                NumberField("Alerta vermelho", critical) { critical = it }
            }
        },
        dismissButton = {
            TextButton(onClick = dismiss) {
                Text("Cancelar", color = Muted)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && tag.isNotBlank() && critical <= warning) {
                        save(
                            Product(
                                id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                                name = name,
                                tag = tag,
                                qty = qty,
                                warning = warning,
                                critical = critical
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Orange)
            ) {
                Text("Salvar")
            }
        }
    )
}

@Composable
private fun NumberField(
    label: String,
    value: Int,
    change: (Int) -> Unit
) {
    Text(
        text = label,
        color = Muted,
        fontSize = 12.sp,
        modifier = Modifier.padding(top = 10.dp)
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        SmallButton("−", Danger) { change((value - 1).coerceAtLeast(0)) }
        Text(
            text = value.toString(),
            color = AppText,
            modifier = Modifier.width(48.dp),
            textAlign = TextAlign.Center
        )
        SmallButton("+", Success) { change(value + 1) }
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    color: Color
) {
    Box(
        modifier = Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) color.copy(alpha = 0.15f) else Surface2)
            .border(
                width = 1.dp,
                color = if (selected) color else Border,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) color else Muted,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
