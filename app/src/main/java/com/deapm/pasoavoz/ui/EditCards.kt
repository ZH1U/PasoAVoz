package com.deapm.pasoavoz.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deapm.pasoavoz.PasoAVozViewModel
import com.deapm.pasoavoz.data.Card

// ---------------- Pantalla "Editar tarjetas" ----------------
@Composable
fun EditCardsScreen(vm: PasoAVozViewModel, onBack: () -> Unit) {
    val cards by vm.cards.collectAsState()
    var editing by remember { mutableStateOf<Card?>(null) }
    var creating by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Card?>(null) }
    var confirmReset by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BackButton(onBack)
            Spacer(Modifier.width(12.dp))
            Text("Editar tarjetas", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        }
        Text("Palabras, imágenes y categorías", fontSize = 14.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { creating = true }, modifier = Modifier.weight(1f)) {
                BtnIcon(Icons.Filled.Add); Text("Nueva tarjeta")
            }
            OutlinedButton(onClick = { confirmReset = true }) { Text("Restaurar") }
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(cards, key = { it.id }) { c ->
                Row(
                    Modifier.fillMaxWidth()
                        .background(cardColor(c), RoundedCornerShape(18.dp))
                        .padding(start = 14.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CardVisual(c, 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c.text, fontWeight = FontWeight.Bold, color = Ink, fontSize = 16.sp)
                        Text(vm.repo.getCategory(c.categoryId).name, color = Ink, fontSize = 12.sp)
                    }
                    IconButton(onClick = { editing = c }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Editar", tint = Ink)
                    }
                    IconButton(onClick = { toDelete = c }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = Ink)
                    }
                }
            }
        }
    }

    if (creating) CardEditorDialog(vm, null, "personalizado") { creating = false }
    editing?.let { c -> CardEditorDialog(vm, c, c.categoryId) { editing = null } }

    toDelete?.let { c ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("¿Eliminar «${c.text}»?") },
            confirmButton = { TextButton(onClick = { vm.deleteCard(c); toDelete = null }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancelar") } }
        )
    }
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("¿Restaurar tarjetas originales?") },
            text = { Text("Se perderán tus cambios, tarjetas nuevas y fotos.") },
            confirmButton = { TextButton(onClick = { vm.resetCards(); confirmReset = false }) { Text("Restaurar") } },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancelar") } }
        )
    }
}

// ---------------- Diálogo para crear o editar una tarjeta ----------------
@Composable
fun CardEditorDialog(vm: PasoAVozViewModel, initial: Card?, defaultCategory: String, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(initial?.text ?: "") }
    var icon by remember { mutableStateOf(initial?.icon ?: "star") }
    var category by remember { mutableStateOf(initial?.categoryId ?: defaultCategory) }
    var core by remember { mutableStateOf(initial?.isCore ?: false) }
    var image by remember { mutableStateOf(initial?.imagePath ?: "") }
    var error by remember { mutableStateOf("") }
    val originalImage = initial?.imagePath ?: ""

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val path = vm.importImage(uri)
            if (path.isNotEmpty()) {
                if (image != originalImage) vm.discardImage(image)
                image = path
                error = ""
            } else error = "No se pudo cargar la imagen."
        }
    }

    fun cancel() {
        if (image.isNotEmpty() && image != originalImage) vm.discardImage(image)
        onDismiss()
    }

    AlertDialog(
        onDismissRequest = { cancel() },
        title = { Text(if (initial == null) "Nueva tarjeta" else "Editar tarjeta") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text, onValueChange = { text = it },
                    label = { Text("Palabra o frase corta") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) { BtnIcon(Icons.Filled.PhotoCamera); Text("Foto") }
                    if (image.isNotEmpty()) {
                        CardVisual(Card(0, text, icon, category, false, image), 44.dp)
                        TextButton(onClick = {
                            if (image != originalImage) vm.discardImage(image)
                            image = ""
                        }) { Text("Quitar") }
                    }
                }

                Text("Ícono (si no usas foto)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                AppIcons.all.entries.chunked(6).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        rowItems.forEach { entry ->
                            val selected = entry.key == icon
                            Box(
                                Modifier.size(38.dp)
                                    .background(if (selected) Blue else Color(0xFFE6E8EF), RoundedCornerShape(10.dp))
                                    .clickable { icon = entry.key },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    entry.value, contentDescription = entry.key,
                                    tint = if (selected) Color.White else Ink,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                Text("Categoría (define el color)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                vm.repo.categories.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { c ->
                            if (category == c.id)
                                Button(onClick = { category = c.id }, modifier = Modifier.weight(1f)) { Text(c.name, fontSize = 12.sp, maxLines = 1) }
                            else
                                OutlinedButton(onClick = { category = c.id }, modifier = Modifier.weight(1f)) { Text(c.name, fontSize = 12.sp, maxLines = 1) }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = core, onCheckedChange = { core = it })
                    Spacer(Modifier.width(8.dp))
                    Text("Mostrar en el tablero principal", fontSize = 14.sp)
                }
                if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val clean = text.replace("|", " ").trim()
                when {
                    clean.isEmpty() -> error = "Escribe la palabra de la tarjeta."
                    clean.length > 24 -> error = "Máximo 24 caracteres."
                    else -> {
                        val card = Card(initial?.id ?: vm.newId(), clean, icon, category, core, image)
                        vm.saveCard(card, initial?.imagePath)
                        onDismiss()
                    }
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = { cancel() }) { Text("Cancelar") } }
    )
}
