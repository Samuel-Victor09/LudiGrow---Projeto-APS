package com.ludigrow.app.ui.clinical

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ludigrow.app.data.local.entity.MapaSensorialEntity
import com.ludigrow.app.data.repository.AlvoEvolucao
import com.ludigrow.app.data.repository.PontoEvolucao
import com.ludigrow.app.data.repository.SessaoDetalhada
import com.ludigrow.app.ui.theme.LudiColors

/**
 * Gráfico de Evolução ABA em Jetpack Compose puro + Alerta de Critério de Domínio (>=80% em 3 sessões seguidas).
 */
@Composable
fun EvolucaoGraficoSection(
    sessoes: List<SessaoDetalhada>,
    evolucaoAlvos: List<AlvoEvolucao>,
    accentColor: Color = LudiColors.CyanPrimary
) {
    val pontosGerais = remember(sessoes) {
        sessoes.reversed().takeLast(8).map {
            PontoEvolucao(data = it.sessao.dataApenas.take(5), percentual = it.taxaAcertoGeral)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Card do Gráfico Geral
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LudiColors.CardLight),
            border = BorderStroke(1.dp, LudiColors.BorderLight)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Evolução das Sessões", fontWeight = FontWeight.Bold, color = LudiColors.TextDark)
                        Text("Meta de domínio ABA: linha verde (80%)", style = MaterialTheme.typography.labelSmall, color = LudiColors.TextMuted)
                    }
                    if (pontosGerais.isNotEmpty()) {
                        Surface(color = LudiColors.GreenLightBg, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                "Última: ${pontosGerais.last().percentual}%",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = LudiColors.GreenPrimary
                            )
                        }
                    }
                }

                if (pontosGerais.isEmpty()) {
                    Text(
                        "Registre sessões para visualizar o gráfico de evolução.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LudiColors.TextMuted
                    )
                } else {
                    LineChartCanvas(pontos = pontosGerais, lineColor = accentColor)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        pontosGerais.forEach { ponto ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${ponto.percentual}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = accentColor)
                                Text(ponto.data, style = MaterialTheme.typography.labelSmall, color = LudiColors.TextMuted)
                            }
                        }
                    }
                }
            }
        }

        // Status por Atividade + Alerta de Critério de Domínio
        if (evolucaoAlvos.isNotEmpty()) {
            Text(
                "CRITÉRIO DE DOMÍNIO POR ATIVIDADE",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = LudiColors.TextMuted
            )

            evolucaoAlvos.forEach { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (item.criterioDominioAtingido) LudiColors.GreenLightBg else LudiColors.CardLight
                    ),
                    border = BorderStroke(
                        if (item.criterioDominioAtingido) 1.5.dp else 1.dp,
                        if (item.criterioDominioAtingido) LudiColors.GreenPrimary else LudiColors.BorderLight
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.alvo.titulo, fontWeight = FontWeight.Bold, color = LudiColors.TextDark, modifier = Modifier.weight(1f))
                            Text(
                                if (item.pontos.isEmpty()) "Sem dados" else "${item.ultimoPercentual}%",
                                fontWeight = FontWeight.ExtraBold,
                                color = if (item.criterioDominioAtingido) LudiColors.GreenPrimary else accentColor
                            )
                        }

                        if (item.pontos.isNotEmpty()) {
                            val ultimas = item.pontos.takeLast(3).joinToString(" → ") { "${it.percentual}%" }
                            Text(
                                "Últimas sessões: $ultimas",
                                style = MaterialTheme.typography.labelSmall,
                                color = LudiColors.TextMuted
                            )
                        }

                        if (item.criterioDominioAtingido) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = LudiColors.GreenPrimary, modifier = Modifier.size(18.dp))
                                Text(
                                    "Critério de Domínio atingido (≥80% em 3 sessões seguidas) — pronto para avançar!",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = LudiColors.GreenPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LineChartCanvas(
    pontos: List<PontoEvolucao>,
    lineColor: Color
) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .padding(vertical = 8.dp, horizontal = 8.dp)
    ) {
        val width = size.width
        val height = size.height

        // Linhas horizontais de grade (0%, 50%, 100%)
        listOf(0f, 0.5f, 1f).forEach { frac ->
            val y = height * (1f - frac)
            drawLine(
                color = Color(0xFFE2E8F0),
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Linha tracejada verde na meta de 80% (Critério de Domínio)
        val yMeta = height * (1f - 0.8f)
        drawLine(
            color = Color(0xFF059669),
            start = Offset(0f, yMeta),
            end = Offset(width, yMeta),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )

        val coords = pontos.mapIndexed { index, ponto ->
            val x = if (pontos.size == 1) width / 2f else (index.toFloat() / (pontos.size - 1)) * width
            val y = height * (1f - (ponto.percentual.coerceIn(0, 100) / 100f))
            Offset(x, y)
        }

        if (coords.size >= 2) {
            val path = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                coords.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        coords.forEach { pt ->
            drawCircle(color = Color.White, radius = 6.dp.toPx(), center = pt)
            drawCircle(color = lineColor, radius = 4.dp.toPx(), center = pt)
        }
    }
}

/**
 * Mapa Compartilhado de Reforçadores (o que motiva hoje) e Gatilhos Sensoriais (o que incomoda).
 * Editável tanto pela AT quanto pelos Pais.
 */
@Composable
fun MapaSensorialSection(
    itens: List<MapaSensorialEntity>,
    onAdd: (tipo: String, descricao: String) -> Unit,
    onDelete: (MapaSensorialEntity) -> Unit
) {
    val reforçadores = remember(itens) { itens.filter { it.tipo == "REFORCADOR" } }
    val gatilhos = remember(itens) { itens.filter { it.tipo == "GATILHO" } }

    var showDialogTipo by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Card de Reforçadores
        MapaCategoryCard(
            title = "O que motiva hoje (Reforçadores)",
            subtitle = "Brinquedos, músicas ou atividades que engajam a criança",
            emptyText = "Nenhum reforçador cadastrado ainda.",
            items = reforçadores,
            accentColor = LudiColors.GreenPrimary,
            bgColor = LudiColors.GreenLightBg,
            icon = Icons.Default.Favorite,
            onAddClick = { showDialogTipo = "REFORCADOR" },
            onDelete = onDelete
        )

        // Card de Gatilhos Sensoriais
        MapaCategoryCard(
            title = "Gatilhos e Sensibilidades",
            subtitle = "Sons, luzes ou situações que geram desconforto",
            emptyText = "Nenhum gatilho sensorial registrado.",
            items = gatilhos,
            accentColor = Color(0xFFD97706),
            bgColor = LudiColors.AmberBg,
            icon = Icons.Default.WarningAmber,
            onAddClick = { showDialogTipo = "GATILHO" },
            onDelete = onDelete
        )
    }

    if (showDialogTipo != null) {
        var descricao by remember { mutableStateOf("") }
        val isReforcador = showDialogTipo == "REFORCADOR"

        AlertDialog(
            onDismissRequest = { showDialogTipo = null },
            title = {
                Text(
                    if (isReforcador) "Novo Reforçador" else "Novo Gatilho Sensorial",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    label = {
                        Text(
                            if (isReforcador) "Ex: Bolha de sabão, massinha..."
                            else "Ex: Barulho de liquidificador, troca brusca..."
                        )
                    },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (descricao.isNotBlank()) {
                        onAdd(showDialogTipo!!, descricao)
                        showDialogTipo = null
                    }
                }) { Text("Adicionar") }
            },
            dismissButton = {
                TextButton(onClick = { showDialogTipo = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun MapaCategoryCard(
    title: String,
    subtitle: String,
    emptyText: String,
    items: List<MapaSensorialEntity>,
    accentColor: Color,
    bgColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onAddClick: () -> Unit,
    onDelete: (MapaSensorialEntity) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = LudiColors.CardLight),
        border = BorderStroke(1.dp, LudiColors.BorderLight)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, color = LudiColors.TextDark)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = LudiColors.TextMuted)
                }
                IconButton(onClick = onAddClick) {
                    Icon(Icons.Default.AddCircle, contentDescription = "Adicionar", tint = accentColor)
                }
            }

            if (items.isEmpty()) {
                Text(emptyText, style = MaterialTheme.typography.bodySmall, color = LudiColors.TextMuted)
            } else {
                items.forEach { item ->
                    Surface(
                        color = bgColor,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.descricao, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = LudiColors.TextDark)
                                Text("Adicionado por ${item.adicionadoPor}", style = MaterialTheme.typography.labelSmall, color = LudiColors.TextMuted)
                            }
                            IconButton(onClick = { onDelete(item) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Remover", tint = LudiColors.TextMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}