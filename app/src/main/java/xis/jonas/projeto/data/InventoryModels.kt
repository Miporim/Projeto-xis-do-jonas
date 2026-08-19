package xis.jonas.projeto.data

import java.util.UUID

data class Product(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val tag: String,
    val qty: Int,
    val warning: Int,
    val critical: Int
)

data class Stock(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val products: List<Product> = emptyList()
)

enum class StockStatus {
    OK,
    WARNING,
    CRITICAL
}

fun Product.status() = when {
    qty <= critical -> StockStatus.CRITICAL
    qty <= warning -> StockStatus.WARNING
    else -> StockStatus.OK
}
