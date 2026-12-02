package com.deapm.pasoavoz.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deapm.pasoavoz.PasoAVozViewModel
import com.deapm.pasoavoz.phrase

// ---------------- Panel del terapeuta ----------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TherapistScreen(vm: PasoAVozViewModel, onEdit: () -> Unit) {
    val cards by vm.cards.collectAsState()
    val challenges by vm.customChallenges.collectAsState()
    val notes by vm.notes.collectAsState()
    val done by vm.doneCount.collectAsState()
    val columns by vm.columns.collectAsState()
    val contact by vm.contact.collectAsState()
    var draft by remember { mutableStateOf(listOf<String>()) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Panel del terapeuta", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)

        SettingBox("Progreso del paciente", "Frases completadas en Práctica") {
            Text("$done", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
            OutlinedButton(onClick = vm::resetProgress) { Text("Reiniciar contador") }
        }

        SettingBox(
            "Retos personalizados",
            if (challenges.isEmpty()) "Ahora se usan los retos de fábrica" else "Estos reemplazan a los de fábrica"
        ) {
            challenges.forEachIndexed { i, ch ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(phrase(ch), modifier = Modifier.weight(1f))
                    IconButton(onClick = { vm.removeChallenge(i) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Borrar reto")
                    }
                }
            }
            Text(
                "Nuevo reto: " + if (draft.isEmpty()) "toca las palabras" else phrase(draft),
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                cards.forEach { c ->
                    Text(
                        c.text,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { if (draft.size < 5) draft = draft + c.text }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { draft = draft.dropLast(1) }, enabled = draft.isNotEmpty()) { Text("Borrar última") }
                Button(onClick = { vm.addChallenge(draft); draft = emptyList() }, enabled = draft.size >= 2) { Text("Guardar reto") }
            }
        }

        SettingBox("Notas del paciente", "Solo se guardan en este teléfono") {
            OutlinedTextField(
                value = notes, onValueChange = vm::saveNotes,
                minLines = 3, modifier = Modifier.fillMaxWidth()
            )
        }

        SettingBox("Editar tarjetas", "Palabras, imágenes y categorías") {
            Button(onClick = onEdit, modifier = Modifier.fillMaxWidth()) {
                BtnIcon(Icons.Filled.Edit); Text("Abrir editor de tarjetas")
            }
        }
        SettingBox("Tamaño del tablero", "Cuántas tarjetas se ven por fila") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 3, 4).forEach { n ->
                    if (columns == n) Button(onClick = { vm.setColumns(n) }, modifier = Modifier.weight(1f)) { Text("$n") }
                    else OutlinedButton(onClick = { vm.setColumns(n) }, modifier = Modifier.weight(1f)) { Text("$n") }
                }
            }
        }
        SettingBox("Contacto de confianza", "Se usa en Emergencia") {
            OutlinedTextField(
                value = contact, onValueChange = vm::saveContact,
                label = { Text("Teléfono") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
