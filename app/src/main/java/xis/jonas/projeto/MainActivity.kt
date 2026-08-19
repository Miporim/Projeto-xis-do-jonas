package xis.jonas.projeto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import xis.jonas.projeto.ui.InventoryApp
import xis.jonas.projeto.ui.theme.ProjetoXisDoJonasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ProjetoXisDoJonasTheme { InventoryApp(applicationContext) } }
    }
}
