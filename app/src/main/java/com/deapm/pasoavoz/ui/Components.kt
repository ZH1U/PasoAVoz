package com.deapm.pasoavoz.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.material3.Card as M3Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deapm.pasoavoz.PasoAVozViewModel
import com.deapm.pasoavoz.data.Card
import com.deapm.pasoavoz.data.CardRepository
import com.deapm.pasoavoz.data.Category

/** Cada tarjeta hereda el color de su categoría. */
fun cardColor(card: Card): Color =
    Color(CardRepository.getInstance().getCategory(card.categoryId).color)

/** Ícono pequeño al inicio del contenido de un botón. */
@Composable
fun RowScope.BtnIcon(icon: ImageVector) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
    Spacer(Modifier.width(8.dp))
}

@Composable
fun BackButton(onClick: () -> Unit) {
    OutlinedButton(onClick = onClick) {
        BtnIcon(Icons.AutoMirrored.Filled.ArrowBack)
        Text("Volver")
    }
}

@Composable
fun WordChip(card: Card) {
    Text(
        card.text,
        color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
        modifier = Modifier
            .background(cardColor(card), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

@Composable
fun SentenceBar(vm: PasoAVozViewModel) {
    val words by vm.sentence.collectAsState()
    Column(
        Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 40.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (words.isEmpty()) {
                Text(
                    "Toca las tarjetas para formar una frase",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            words.forEach { WordChip(it) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = vm::speakSentence,
                enabled = words.isNotEmpty(),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                BtnIcon(Icons.AutoMirrored.Filled.VolumeUp)
                Text("Reproducir", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = vm::backspace, enabled = words.isNotEmpty(), modifier = Modifier.height(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Borrar la última palabra")
            }
            OutlinedButton(onClick = vm::clearSentence, enabled = words.isNotEmpty(), modifier = Modifier.height(48.dp)) {
                Icon(Icons.Filled.Delete, contentDescription = "Borrar toda la frase")
            }
        }
    }
}

/** Muestra la foto de la tarjeta; si no tiene, su ícono; si tampoco, la inicial de la palabra. */
@Composable
fun CardVisual(card: Card, size: Dp = 56.dp) {
    val bitmap = remember(card.imagePath) {
        if (card.imagePath.isNotEmpty()) BitmapFactory.decodeFile(card.imagePath)?.asImageBitmap() else null
    }
    val icon = AppIcons.get(card.icon)
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = card.text,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(RoundedCornerShape(14.dp))
        )
    } else {
        Box(
            Modifier.size(size).background(Color.White.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = card.text, tint = Ink, modifier = Modifier.size(size * 0.6f))
            } else {
                Text(card.text.take(1).uppercase(), fontSize = (size.value * 0.45f).sp, fontWeight = FontWeight.Bold, color = Ink)
            }
        }
    }
}

/** Ícono de una categoría sobre un círculo claro. */
@Composable
fun CategoryIcon(category: Category, size: Dp = 48.dp) {
    Box(
        Modifier.size(size).background(Color.White.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        AppIcons.get(category.icon)?.let {
            Icon(it, contentDescription = category.name, tint = Ink, modifier = Modifier.size(size * 0.6f))
        }
    }
}

@Composable
fun CardTile(card: Card, onTap: (Card) -> Unit) {
    val haptic = LocalHapticFeedback.current
    M3Card(
        modifier = Modifier.aspectRatio(1f).clickable {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onTap(card)
        },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor(card))
    ) {
        Column(
            Modifier.fillMaxSize().padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CardVisual(card, 48.dp)
            Spacer(Modifier.height(6.dp))
            Text(card.text, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}

@Composable
fun CardGrid(cards: List<Card>, columns: Int, onTap: (Card) -> Unit, onMore: (() -> Unit)? = null) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(cards, key = { it.id }) { CardTile(it, onTap) }
        if (onMore != null) {
            item {
                M3Card(
                    modifier = Modifier.aspectRatio(1f).clickable { onMore() },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE6E8EF))
                ) {
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = Ink, modifier = Modifier.size(34.dp))
                        Text("Más", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
                    }
                }
            }
        }
    }
}

/**
 * Logo: un globo de diálogo (la voz) con barras que suben como escalones (el paso).
 * Es el mismo dibujo del ícono de la app.
 */
@Composable
fun LogoMark(size: Dp) {
    Box(
        Modifier.size(size).background(Blue, RoundedCornerShape(size * 0.24f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val k = this.size.width / 108f * 1.35f
            val ox = this.size.width / 2f - 54f * k
            val oy = this.size.height / 2f - 55f * k
            fun o(x: Float, y: Float) = Offset(ox + x * k, oy + y * k)

            drawRoundRect(
                Color.White, topLeft = o(26f, 30f),
                size = Size(56f * k, 38f * k), cornerRadius = CornerRadius(10f * k)
            )
            val tail = Path().apply {
                moveTo(o(36f, 62f).x, o(36f, 62f).y)
                lineTo(o(54f, 68f).x, o(54f, 68f).y)
                lineTo(o(36f, 80f).x, o(36f, 80f).y)
                close()
            }
            drawPath(tail, Color.White)
            listOf(8f, 14f, 20f, 26f).forEachIndexed { i, h ->
                val x = 37.5f + i * 11f
                drawLine(Blue, o(x, 58f), o(x, 64f - h), strokeWidth = 6f * k, cap = StrokeCap.Round)
            }
        }
    }
}
