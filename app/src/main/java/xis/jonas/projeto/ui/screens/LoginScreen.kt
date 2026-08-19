package xis.jonas.projeto.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xis.jonas.projeto.ui.*
import xis.jonas.projeto.ui.components.AppField

@Composable
fun LoginScreen(
    onAuthenticate: (String, String, Boolean, (Result<Unit>) -> Unit) -> Unit,
    onEnter: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf("") }
    var createAccount by rememberSaveable { mutableStateOf(false) }
    var loading by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Orange.copy(.15f))
                .border(1.dp, Orange.copy(.35f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("📦", fontSize = 26.sp)
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Controle de\nEstoque",
            color = AppText,
            fontSize = 31.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 37.sp
        )

        Text(
            text = "Gerencie seu estoque com facilidade",
            color = Muted,
            modifier = Modifier.padding(top = 8.dp, bottom = 34.dp)
        )

        AppField(
            label = "E-MAIL",
            placeholder = "seu@email.com",
            value = email,
            onValueChange = {
                email = it
                error = ""
            },
            type = KeyboardType.Email
        )

        Spacer(Modifier.height(14.dp))

        AppField(
            label = "SENHA",
            placeholder = "••••••••",
            value = password,
            onValueChange = {
                password = it
                error = ""
            },
            type = KeyboardType.Password,
            secret = true
        )

        if (error.isNotEmpty()) {
            Text(
                text = error,
                color = Danger,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    error = "Preencha todos os campos"
                } else if (password.length < 6) {
                    error = "A senha precisa ter pelo menos 6 caracteres"
                } else {
                    loading = true
                    error = ""
                    onAuthenticate(email.trim(), password, createAccount) { result ->
                        loading = false
                        result.onSuccess { onEnter() }
                            .onFailure { error = it.localizedMessage ?: "Não foi possível autenticar" }
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp)
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Orange),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (loading) "Aguarde..." else if (createAccount) "Criar conta" else "Entrar",
                fontWeight = FontWeight.Bold
            )
        }

        TextButton(
            onClick = {
                createAccount = !createAccount
                error = ""
            },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 8.dp)
        ) {
            Text(
                text = if (createAccount) "Já possui conta? Entrar" else "Não possui conta? Criar conta",
                color = Orange
            )
        }
    }
}
