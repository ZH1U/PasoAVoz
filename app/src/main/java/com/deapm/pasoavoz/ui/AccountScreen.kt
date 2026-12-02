package com.deapm.pasoavoz.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deapm.pasoavoz.PasoAVozViewModel

// ---------------- Cuenta (iniciar sesión / crear cuenta, opcional) ----------------
@Composable
fun AccountScreen(vm: PasoAVozViewModel, requireLogin: Boolean, onBack: () -> Unit, onDone: () -> Unit) {
    var creating by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf(vm.chosenRole) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BackButton(onBack)
            Spacer(Modifier.width(12.dp))
            Text("Cuenta", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Choice("Iniciar sesión", !creating, Modifier.weight(1f)) { creating = false; error = "" }
            Choice("Crear cuenta", creating, Modifier.weight(1f)) { creating = true; error = "" }
        }
        if (creating && !requireLogin) {
            Text("Tipo de cuenta", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Choice("Paciente o familiar", role == "paciente", Modifier.weight(1f)) { role = "paciente"; vm.chosenRole = role }
                Choice("Terapeuta", role == "terapeuta", Modifier.weight(1f)) { role = "terapeuta"; vm.chosenRole = role }
            }
        } else if (!creating) {
            Text("Si ya tienes cuenta, se abrirá con el tipo con el que la creaste.", fontSize = 13.sp)
        }

        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Correo electrónico") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Contraseña (mínimo 6 caracteres)") }, singleLine = true,
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        TextButton(onClick = { visible = !visible }) { Text(if (visible) "Ocultar contraseña" else "Mostrar contraseña") }

        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)

        Button(
            onClick = {
                val result = if (creating) vm.register(email, password) else vm.login(email, password)
                if (result != null) error = result
                else if (requireLogin && vm.account.value.role != "terapeuta") {
                    vm.logout()
                    error = "Esa cuenta es de paciente. Entra con una cuenta de terapeuta o crea una nueva."
                } else onDone()
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text(if (creating) "Crear cuenta" else "Iniciar sesión", fontWeight = FontWeight.Bold) }

        if (!requireLogin) {
            TextButton(onClick = onDone, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Continuar sin cuenta")
            }
        }
        Text(
            (if (requireLogin) "La cuenta de terapeuta es obligatoria. " else "La cuenta es opcional para pacientes. ") +
                    "Puedes tener varias cuentas en este teléfono. Se guardan solo aquí (la contraseña se guarda cifrada) " +
                    "y no se sincronizan con otros dispositivos.",
            fontSize = 13.sp, textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun Choice(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    if (selected) Button(onClick = onClick, modifier = modifier) { Text(label, maxLines = 1, fontSize = 13.sp) }
    else OutlinedButton(onClick = onClick, modifier = modifier) { Text(label, maxLines = 1, fontSize = 13.sp) }
}
