package com.deapm.pasoavoz.ui

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Sick
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Support
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.*
import androidx.compose.material3.Card as M3Card
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deapm.pasoavoz.PasoAVozViewModel
import com.deapm.pasoavoz.data.Card
import com.deapm.pasoavoz.phrase

/** true cuando el teléfono está girado (horizontal). */
@Composable
fun isLandscape(): Boolean =
    LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

// ---------------- Bienvenida ----------------
@Composable
fun WelcomeScreen(onPatient: () -> Unit, onTherapist: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        LogoMark(112.dp)
        Text("Paso a Voz", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "Comunícate con tarjetas, pictogramas y voz",
            fontSize = 16.sp, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text("¿Quién usa la app?", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        RoleCard(Icons.Filled.Person, "Paciente o familiar", "Para comunicarse y usar el tablero", Color(0xFFA8EFB9), onPatient)
        RoleCard(Icons.Filled.RecordVoiceOver, "Terapeuta", "Para ajustar tablero, voz y contacto", Color(0xFFF4B183), onTherapist)
        Text(
            "La cuenta es opcional y no necesita internet: tus datos se quedan en este teléfono.",
            fontSize = 13.sp, textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun RoleCard(icon: ImageVector, title: String, sub: String, color: Color, onClick: () -> Unit) {
    M3Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Ink, modifier = Modifier.size(40.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text(sub, fontSize = 14.sp, color = Ink)
            }
        }
    }
}

// ---------------- Teclado (lector de tarjetas) ----------------
@Composable
fun HomeScreen(vm: PasoAVozViewModel, onMore: () -> Unit) {
    val columns by vm.columns.collectAsState()
    val cards by vm.cards.collectAsState()
    val core = remember(cards) { cards.filter { it.isCore } }

    if (isLandscape()) {
        // Horizontal: la frase a la izquierda y las tarjetas a la derecha
        Row(Modifier.fillMaxSize().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(
                Modifier.weight(0.4f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Lector de tarjetas", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                SentenceBar(vm)
            }
            Box(Modifier.weight(0.6f)) { CardGrid(core, columns, vm::addWord, onMore) }
        }
    } else {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Lector de tarjetas", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            SentenceBar(vm)
            CardGrid(core, columns, vm::addWord, onMore)
        }
    }
}

// ---------------- Emergencia ----------------
private data class Alert(val icon: ImageVector, val title: String, val sub: String, val phrase: String, val color: Color)

private val alerts = listOf(
    Alert(Icons.Filled.Wc, "Baño", "Necesito ir", "Necesito ir al baño", Color(0xFF3F8FD6)),
    Alert(Icons.Filled.Support, "Ayuda", "Llamar a alguien", "Necesito ayuda", Color(0xFFD93A32)),
    Alert(Icons.Filled.Sick, "Malestar", "Avisar que me siento mal", "Me siento mal", Color(0xFFC2409A)),
    Alert(Icons.Filled.Bolt, "Dolor", "Avisar que me duele", "Me duele", Color(0xFFD9772B))
)

@Composable
private fun AlertCard(a: Alert, modifier: Modifier, onClick: () -> Unit) {
    M3Card(
        modifier = modifier.height(88.dp).clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = a.color)
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(a.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(a.title, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text(a.sub, fontSize = 13.sp, color = Color.White)
            }
        }
    }
}

@Composable
fun EmergencyScreen(vm: PasoAVozViewModel) {
    val context = LocalContext.current
    val contact by vm.contact.collectAsState()
    var said by remember { mutableStateOf("") }
    val landscape = isLandscape()

    fun dial(n: String) = context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$n")))
    fun announce(a: Alert) { said = a.phrase; vm.speak(a.phrase) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Emergencia", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Text("Toca una opción para avisar en voz alta", fontSize = 14.sp)

        if (landscape) {
            alerts.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { a -> AlertCard(a, Modifier.weight(1f)) { announce(a) } }
                }
            }
        } else {
            alerts.forEach { a -> AlertCard(a, Modifier.fillMaxWidth()) { announce(a) } }
        }

        if (said.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Dicho en voz alta: «$said»", fontWeight = FontWeight.SemiBold)
            }
        }

        if (landscape) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { dial(contact) }, enabled = contact.isNotBlank(),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) { BtnIcon(Icons.Filled.Call); Text("Llamar a mi contacto de confianza") }
                OutlinedButton(onClick = { dial("911") }, modifier = Modifier.weight(1f).height(52.dp)) {
                    BtnIcon(Icons.Filled.LocalHospital); Text("Llamar al 911")
                }
            }
        } else {
            Button(
                onClick = { dial(contact) }, enabled = contact.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { BtnIcon(Icons.Filled.Call); Text("Llamar a mi contacto de confianza") }
            OutlinedButton(onClick = { dial("911") }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                BtnIcon(Icons.Filled.LocalHospital); Text("Llamar al 911")
            }
        }
    }
}

// ---------------- Categorías ----------------
@Composable
private fun CategoryControls(vm: PasoAVozViewModel, cat: com.deapm.pasoavoz.data.Category, onNew: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BackButton { vm.selectCategory(null) }
        Spacer(Modifier.width(12.dp))
        Text(cat.name, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
    }
    SentenceBar(vm)
    OutlinedButton(onClick = onNew, modifier = Modifier.fillMaxWidth()) {
        BtnIcon(Icons.Filled.Add); Text("Nueva tarjeta aquí")
    }
}

@Composable
fun CategoriesScreen(vm: PasoAVozViewModel) {
    val category by vm.category.collectAsState()
    val columns by vm.columns.collectAsState()
    val cards by vm.cards.collectAsState()
    var creating by remember { mutableStateOf(false) }
    val landscape = isLandscape()
    val cat = category

    if (cat == null) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Categorías", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (landscape) 4 else 2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(vm.repo.listedCategories, key = { it.id }) { c ->
                    M3Card(
                        modifier = Modifier.fillMaxWidth().height(if (landscape) 104.dp else 120.dp).clickable { vm.selectCategory(c) },
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(c.color))
                    ) {
                        Column(
                            Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CategoryIcon(c, if (landscape) 40.dp else 48.dp)
                            Spacer(Modifier.height(6.dp))
                            Text(c.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                        }
                    }
                }
            }
        }
    } else {
        val list = remember(cat, cards) { cards.filter { it.categoryId == cat.id } }
        if (landscape) {
            Row(Modifier.fillMaxSize().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(
                    Modifier.weight(0.4f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) { CategoryControls(vm, cat) { creating = true } }
                Box(Modifier.weight(0.6f)) {
                    if (list.isEmpty()) Text("Aún no hay tarjetas en esta categoría.")
                    else CardGrid(list, columns, vm::addWord)
                }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CategoryControls(vm, cat) { creating = true }
                if (list.isEmpty()) Text("Aún no hay tarjetas en esta categoría.")
                else CardGrid(list, columns, vm::addWord)
            }
        }
    }

    if (creating && cat != null) CardEditorDialog(vm, null, cat.id) { creating = false }
}

// ---------------- Práctica ----------------
private val challenges = listOf(
    listOf("Quiero", "Agua"),
    listOf("Yo", "Quiero", "Sopa"),
    listOf("Yo", "Quiero", "Jugar")
)
private val pool = listOf("Pan", "Tú", "Ir", "Fruta")

@Composable
private fun ResultLine(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PracticeScreen(vm: PasoAVozViewModel) {
    val cards by vm.cards.collectAsState()
    fun byText(t: String): Card? = cards.find { it.text == t }

    // Solo los retos cuyas tarjetas existen (el usuario pudo editarlas o borrarlas)
    val custom by vm.customChallenges.collectAsState()
    val source = if (custom.isEmpty()) challenges else custom
    val list = remember(cards, source) { source.filter { ch -> ch.all { w -> cards.any { it.text == w } } } }

    var index by remember { mutableIntStateOf(0) }
    var built by remember { mutableStateOf(listOf<String>()) }
    var wrong by remember { mutableStateOf(false) }

    if (list.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text("Reto de hoy", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(12.dp))
            Text("Para practicar se necesitan las tarjetas básicas (Yo, Quiero, Agua, Sopa, Jugar). Restáuralas en Ajustes → Editar tarjetas.")
        }
        return
    }

    val i = index.coerceIn(0, list.lastIndex)
    val target = list[i]
    val done = built.size == target.size
    val finished = done && i == list.lastIndex
    val options = remember(i, list) { (target + pool.filter { it !in target }.take(2)).shuffled() }

    fun pick(c: Card) {
        if (c.text == target[built.size]) {
            wrong = false
            built = built + c.text
            if (built.size == target.size) { vm.speak(phrase(built)); vm.registerDone() }
        } else wrong = true
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Reto de hoy", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        LinearProgressIndicator(
            progress = { (i + if (done) 1 else 0) / list.size.toFloat() },
            modifier = Modifier.fillMaxWidth()
        )
        Text("Reto ${i + 1} de ${list.size}", fontSize = 14.sp)

        Column(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(if (custom.isNotEmpty()) "Tu terapeuta te dejó este reto" else "Reto de práctica", fontSize = 13.sp)
            Text("Construye: «${phrase(target)}»", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = { vm.speak(phrase(target)) }) {
                BtnIcon(Icons.AutoMirrored.Filled.VolumeUp); Text("Escuchar el modelo")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            target.indices.forEach { k ->
                if (k < built.size) {
                    byText(built[k])?.let { WordChip(it) }
                } else {
                    Text(
                        "?", fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(50))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }

        when {
            finished -> ResultLine("¡Terminaste los retos de hoy!")
            done -> ResultLine("¡Muy bien!")
            wrong -> Text("Casi… ¡intenta otra vez!", fontSize = 16.sp)
        }

        if (!done) {
            val perRow = if (isLandscape()) 4 else 2
            options.chunked(perRow).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEach { name ->
                        Box(Modifier.weight(1f)) { byText(name)?.let { CardTile(it, ::pick) } }
                    }
                    repeat(perRow - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        } else {
            Button(
                onClick = {
                    index = if (finished) 0 else i + 1
                    built = emptyList(); wrong = false
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text(if (finished) "Empezar de nuevo" else "Siguiente reto") }
        }
    }
}

// ---------------- Ajustes ----------------
@Composable
fun SettingsScreen(vm: PasoAVozViewModel, onEdit: () -> Unit, onAccount: () -> Unit) {
    val rate by vm.rate.collectAsState()
    val dark by vm.dark.collectAsState()
    val account by vm.account.collectAsState()
    val animMode by vm.animMode.collectAsState()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Ajustes", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)

        SettingBox("Voz", "Velocidad del reproductor: ${"%.1f".format(rate)}x") {
            Slider(value = rate, onValueChange = vm::setRate, valueRange = 0.5f..1.5f)
            OutlinedButton(onClick = { vm.speak("Hola, soy Paso a Voz") }) {
                BtnIcon(Icons.AutoMirrored.Filled.VolumeUp); Text("Probar voz")
            }
        }
        SettingBox("Modo oscuro", "Menos brillo y fatiga visual") {
            Switch(checked = dark, onCheckedChange = vm::setDark)
        }

        SettingBox("Animaciones", "Velocidad y estilo de las transiciones") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Lentas", "Neutrales", "Avanzadas").forEachIndexed { i, name ->
                    if (animMode == i)
                        Button(onClick = { vm.setAnimMode(i) }, modifier = Modifier.weight(1f)) { Text(name, fontSize = 12.sp, maxLines = 1) }
                    else
                        OutlinedButton(onClick = { vm.setAnimMode(i) }, modifier = Modifier.weight(1f)) { Text(name, fontSize = 12.sp, maxLines = 1) }
                }
            }
        }

        SettingBox("Cuenta", if (account.loggedIn) "Sesión iniciada: ${account.email}" + (if (account.role == "terapeuta") " · Terapeuta" else "") else "Opcional, solo en este teléfono") {
            if (account.loggedIn) OutlinedButton(onClick = vm::logout) { Text("Cerrar sesión") }
            else Button(onClick = onAccount) { Text("Iniciar sesión o crear cuenta") }
        }
    }
}

@Composable
fun SettingBox(title: String, sub: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(sub, fontSize = 13.sp)
        content()
    }
}
