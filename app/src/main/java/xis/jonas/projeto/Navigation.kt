package xis.jonas.projeto

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import xis.jonas.projeto.data.Stock
import xis.jonas.projeto.ui.screens.InventoryScreen
import xis.jonas.projeto.ui.screens.LoginScreen
import xis.jonas.projeto.ui.screens.StocksScreen

/** Todas as rotas do app ficam centralizadas aqui. */
object Routes {
    const val Login = "login"
    const val Stocks = "stocks"
    const val Items = "items/{stockId}"
    fun items(stockId: String) = "items/$stockId"
}

@Composable
fun InventoryNavigation(
    stocks: List<Stock>,
    onStocksChange: (List<Stock>) -> Unit,
    onAuthenticate: (String, String, Boolean, (Result<Unit>) -> Unit) -> Unit,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.Login) {
        composable(Routes.Login) {
            LoginScreen(onAuthenticate = onAuthenticate) {
                navController.navigate(Routes.Stocks) {
                    popUpTo(Routes.Login) { inclusive = true }
                }
            }
        }
        composable(Routes.Stocks) {
            StocksScreen(
                stocks = stocks,
                onAdd = { name -> onStocksChange(stocks + Stock(name = name)) },
                onDelete = { id -> onStocksChange(stocks.filterNot { it.id == id }) },
                onOpen = { id -> navController.navigate(Routes.items(id)) },
                onLogout = {
                    onLogout()
                    navController.navigate(Routes.Login) {
                        popUpTo(Routes.Stocks) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.Items) { entry ->
            val stockId = entry.arguments?.getString("stockId")
            val stock = stocks.firstOrNull { it.id == stockId }
            if (stock == null) {
                navController.popBackStack()
            } else {
                InventoryScreen(
                    stock = stock,
                    onBack = { navController.popBackStack() },
                    onChange = { updated ->
                        onStocksChange(stocks.map { if (it.id == updated.id) updated else it })
                    }
                )
            }
        }
    }
}
