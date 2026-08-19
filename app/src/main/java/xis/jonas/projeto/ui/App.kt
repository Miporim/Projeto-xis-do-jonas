package xis.jonas.projeto.ui

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import xis.jonas.projeto.InventoryNavigation
import xis.jonas.projeto.data.LocalInventoryStore
import xis.jonas.projeto.data.FirebaseInventoryRepository

@Composable
fun InventoryApp(context: Context) {
    var stocks by remember { mutableStateOf(LocalInventoryStore.load(context)) }
    val firebase = remember { FirebaseInventoryRepository() }
    var triggerSync by remember { mutableStateOf(0) }

    // Listener de tempo real
    LaunchedEffect(triggerSync) {
        if (firebase.isSignedIn) {
            val listener = firebase.listenToStocks { result ->
                result.onSuccess { 
                    if (it != stocks) stocks = it 
                }
            }
        }
    }

    LaunchedEffect(stocks) {
        LocalInventoryStore.save(context, stocks)
        if (firebase.isSignedIn) firebase.saveStocks(stocks) { }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        InventoryNavigation(
            stocks = stocks,
            onStocksChange = { stocks = it },
            onAuthenticate = { email, password, createAccount, onResult ->
                val authenticated: (Result<Unit>) -> Unit = { authResult ->
                    if (authResult.isFailure) onResult(authResult)
                    else {
                        triggerSync++ // Ativa o listener após login
                        onResult(Result.success(Unit))
                    }
                }
                if (createAccount) firebase.createAccount(email, password, authenticated)
                else firebase.signIn(email, password, authenticated)
            },
            onLogout = {
                firebase.signOut()
                stocks = emptyList()
                triggerSync++
            }
        )
    }
}
