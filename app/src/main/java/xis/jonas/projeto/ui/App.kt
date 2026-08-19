package xis.jonas.projeto.ui

import android.content.Context
import androidx.compose.runtime.*
import xis.jonas.projeto.InventoryNavigation
import xis.jonas.projeto.data.LocalInventoryStore
import xis.jonas.projeto.data.FirebaseInventoryRepository

@Composable
fun InventoryApp(context: Context) {
    var stocks by remember { mutableStateOf(LocalInventoryStore.load(context)) }
    val firebase = remember { FirebaseInventoryRepository() }
    LaunchedEffect(stocks) {
        LocalInventoryStore.save(context, stocks)
        if (firebase.isSignedIn) firebase.saveStocks(stocks) { }
    }
    InventoryNavigation(
        stocks = stocks,
        onStocksChange = { stocks = it },
        onAuthenticate = { email, password, createAccount, onResult ->
            val authenticated: (Result<Unit>) -> Unit = { authResult ->
                if (authResult.isFailure) onResult(authResult)
                else firebase.loadStocks { stocksResult ->
                    stocksResult.onSuccess { stocks = it }
                    onResult(stocksResult.map { Unit })
                }
            }
            if (createAccount) firebase.createAccount(email, password, authenticated)
            else firebase.signIn(email, password, authenticated)
        }
    )
}
