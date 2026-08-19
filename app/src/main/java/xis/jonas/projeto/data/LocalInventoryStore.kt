package xis.jonas.projeto.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object LocalInventoryStore {
    private const val File = "inventory"
    private const val Key = "stocks"

    fun load(context: Context): List<Stock> = runCatching {
        val data = JSONArray(
            context.getSharedPreferences(File, Context.MODE_PRIVATE)
                .getString(Key, "[]")
        )
        List(data.length()) { index ->
            data.getJSONObject(index).toStock()
        }
    }.getOrDefault(emptyList())

    fun save(context: Context, stocks: List<Stock>) {
        context.getSharedPreferences(File, Context.MODE_PRIVATE)
            .edit()
            .putString(Key, JSONArray().apply {
                stocks.forEach { put(it.toJson()) }
            }.toString())
            .apply()
    }

    private fun Stock.toJson() = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("products", JSONArray().apply {
            products.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("tag", p.tag)
                    put("qty", p.qty)
                    put("warning", p.warning)
                    put("critical", p.critical)
                })
            }
        })
    }

    private fun JSONObject.toStock(): Stock {
        val productsJson = getJSONArray("products")
        val products = List(productsJson.length()) { i ->
            val p = productsJson.getJSONObject(i)
            Product(
                id = p.getString("id"),
                name = p.getString("name"),
                tag = p.getString("tag"),
                qty = p.getInt("qty"),
                warning = p.getInt("warning"),
                critical = p.getInt("critical")
            )
        }
        return Stock(
            id = getString("id"),
            name = getString("name"),
            products = products
        )
    }
}
