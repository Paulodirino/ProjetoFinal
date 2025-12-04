package com.example.projetofinal.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.projetofinal.util.CredentialsManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginClicked: (email: String, password: String, save: Boolean) -> Unit,
    onSignUpClicked: () -> Unit
) {
    val context = LocalContext.current
    val credentialsManager = remember { CredentialsManager(context) }

    // Carrega as credenciais salvas apenas uma vez, quando a tela é criada
    val savedCredentials = remember { credentialsManager.loadCredentials() }

    var email by remember { mutableStateOf(savedCredentials?.first ?: "") }
    var password by remember { mutableStateOf(savedCredentials?.second ?: "") }
    var saveCredentials by remember { mutableStateOf(savedCredentials?.third ?: false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Login") }) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Bem-vindo", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Senha") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = saveCredentials,
                    onCheckedChange = { saveCredentials = it }
                )
                Text("Salvar usuário e senha")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onLoginClicked(email, password, saveCredentials) },
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                Text("Entrar")
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onSignUpClicked) {
                Text("Não tem uma conta? Cadastre-se")
            }
        }
    }
}
