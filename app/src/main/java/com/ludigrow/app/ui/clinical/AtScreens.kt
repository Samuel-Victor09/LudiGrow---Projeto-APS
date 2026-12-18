package com.ludigrow.app.ui.clinical

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ludigrow.app.data.local.entity.*
import com.ludigrow.app.data.repository.SessaoDetalhada
import com.ludigrow.app.ui.theme.LudiColors
import java.io.File

fun copyImageToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val input = context.contentResolver.openInputStream(uri) ?: return null
        val file = File(context.filesDir, "img_${System.currentTimeMillis()}.jpg")
        file.outputStream().use { output -> input.copyTo(output) }
        input.close()
        file.absolutePath
    } catch (_: Exception) {
        null
    }
}

@Composable
fun rememberLocalImageBitmap(path: String?): ImageBitmap? {
    return remember(path) {
        if (path.isNullOrBlank()) null
        else try {
            val file = File(path)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
        } catch (_: Exception) {
            null
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtHomeScreen(
    atUser: UserEntity,
    viewModel: ClinicalViewModel,
    onOpenCrianca: (CriancaEntity) -> Unit,
    onLogout: () -> Unit
) {
    val criancas by viewModel.criancas.collectAsState()
    val feedback by viewModel.feedbackMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showDialog by remember { mutableStateOf(false) }
    var editingCrianca by remember { mutableStateOf<CriancaEntity?>(null) }

    LaunchedEffect(atUser.id) { viewModel.loadCriancasForAt(atUser.id) }
    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        containerColor = LudiColors.BgPage,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LudiColors.CardLight),
                title = {
                    Column {
                        Text("MÓDULO DA AT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = LudiColors.CyanPrimary)
                        Text("Pacientes — ${atUser.name}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = LudiColors.TextDark)
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sair", tint = LudiColors.TextMuted)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingCrianca = null; showDialog = true },
                containerColor = LudiColors.CyanPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar criança")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (criancas.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp), contentAlignment = Alignment.Center) {
                Text("Nenhuma criança cadastrada ainda. Toque no + para começar.", color = LudiColors.TextMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(criancas, key = { it.id }) { crianca ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenCrianca(crianca) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = LudiColors.CardLight),
                        border = BorderStroke(1.dp, LudiColors.BorderLight)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(LudiColors.CyanLightBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    crianca.nome.take(1).uppercase(),
                                    color = LudiColors.CyanPrimary,
                                    fontWeight = FontWeight.Black,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(crianca.nome, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = LudiColors.TextDark)
                                Text("${crianca.dataNascimento} • ${crianca.nivelSuporte}", style = MaterialTheme.typography.bodySmall, color = LudiColors.TextMuted)
                                Text("Pai/Resp.: ${crianca.responsavelEmail}", style = MaterialTheme.typography.labelSmall, color = LudiColors.CyanPrimary)
                            }
                            IconButton(onClick = { editingCrianca = crianca; showDialog = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = LudiColors.TextMuted)
                            }
                            IconButton(onClick = { viewModel.deleteCrianca(crianca) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        CriancaFormDialog(
            initial = editingCrianca,
            onDismiss = { showDialog = false },
            onSave = { nome, dataNasc, nivel, respEmail ->
                viewModel.saveCrianca(
                    id = editingCrianca?.id ?: 0L,
                    nome = nome,
                    dataNascimento = dataNasc,
                    nivelSuporte = nivel,
                    atId = atUser.id,
                    responsavelEmail = respEmail
                )
                showDialog = false
            }
        )
    }
}

@Composable
private fun CriancaFormDialog(
    initial: CriancaEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var nome by remember { mutableStateOf(initial?.nome.orEmpty()) }
    var dataNasc by remember { mutableStateOf(initial?.dataNascimento.orEmpty()) }
    var nivel by remember { mutableStateOf(initial?.nivelSuporte ?: "Nível 1") }
    var respEmail by remember { mutableStateOf(initial?.responsavelEmail.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nova Criança" else "Editar Criança", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome") }, singleLine = true)
                OutlinedTextField(value = dataNasc, onValueChange = { dataNasc = it }, label = { Text("Data de Nascimento (dd/mm/aaaa)") }, singleLine = true)
                OutlinedTextField(value = nivel, onValueChange = { nivel = it }, label = { Text("Nível de Suporte") }, singleLine = true)
                OutlinedTextField(value = respEmail, onValueChange = { respEmail = it }, label = { Text("E-mail do Pai/Responsável") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(nome, dataNasc, nivel, respEmail) }) { Text("Salvar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CriancaDetailScreen(
    atUser: UserEntity,
    crianca: CriancaEntity,
    viewModel: ClinicalViewModel,
    onOpenRegistroSessao: () -> Unit,
    onBack: () -> Unit
) {
    val alvos by viewModel.alvos.collectAsState()
    val sessoes by viewModel.sessoesDetalhadas.collectAsState()
    val evolucaoAlvos by viewModel.evolucaoAlvos.collectAsState()
    val mapaSensorial by viewModel.mapaSensorial.collectAsState()
    val feedback by viewModel.feedbackMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showAlvoDialog by remember { mutableStateOf(false) }
    var editingAlvo by remember { mutableStateOf<AlvoAbaEntity?>(null) }

    LaunchedEffect(crianca.id) { viewModel.selectCrianca(crianca) }
    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        containerColor = LudiColors.BgPage,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LudiColors.CardLight),
                title = {
                    Column {
                        Text("PACIENTE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = LudiColors.CyanPrimary)
                        Text(crianca.nome, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = LudiColors.TextDark)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 1) {
                ExtendedFloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) {
                            editingAlvo = null
                            showAlvoDialog = true
                        } else {
                            onOpenRegistroSessao()
                        }
                    },
                    containerColor = LudiColors.CyanPrimary,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text(if (selectedTab == 0) "Nova Atividade" else "Registrar Sessão") }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 8.dp,
                containerColor = LudiColors.CardLight,
                contentColor = LudiColors.CyanPrimary
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Atividades (${alvos.size})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Sessões (${sessoes.size})") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Evolução") })
                Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Mapa (${mapaSensorial.size})") })
            }

            when (selectedTab) {
                0 -> {
                    if (alvos.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text("Nenhuma atividade cadastrada. Toque em 'Nova Atividade' para definir os alvos e parâmetros.", color = LudiColors.TextMuted)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(alvos, key = { it.id }) { alvo ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = LudiColors.CardLight),
                                    border = BorderStroke(1.dp, LudiColors.BorderLight)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(alvo.titulo, fontWeight = FontWeight.Bold, color = LudiColors.TextDark)
                                            Text("${alvo.categoria} • ${alvo.status}", style = MaterialTheme.typography.bodySmall, color = LudiColors.CyanPrimary)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                "Parâmetros: ${alvo.getParametrosList().joinToString(" | ")}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = LudiColors.TextMuted
                                            )
                                        }
                                        IconButton(onClick = { editingAlvo = alvo; showAlvoDialog = true }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Editar", tint = LudiColors.TextMuted)
                                        }
                                        IconButton(onClick = { viewModel.deleteAlvo(alvo) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (sessoes.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text("Nenhuma sessão registrada ainda. Toque em 'Registrar Sessão'.", color = LudiColors.TextMuted)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(sessoes, key = { it.sessao.id }) { detalhada ->
                                SessaoHistoryCard(
                                    detalhada = detalhada,
                                    onDelete = { viewModel.deleteSessao(detalhada.sessao) }
                                )
                            }
                        }
                    }
                }

                2 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        EvolucaoGraficoSection(
                            sessoes = sessoes,
                            evolucaoAlvos = evolucaoAlvos,
                            accentColor = LudiColors.CyanPrimary
                        )
                    }
                }

                3 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        MapaSensorialSection(
                            itens = mapaSensorial,
                            onAdd = { tipo, desc ->
                                viewModel.addItemMapaSensorial(
                                    criancaId = crianca.id,
                                    tipo = tipo,
                                    descricao = desc,
                                    adicionadoPor = "AT ${atUser.name}"
                                )
                            },
                            onDelete = { viewModel.deleteItemMapaSensorial(it) }
                        )
                    }
                }
            }
        }
    }

    if (showAlvoDialog) {
        AlvoFormDialog(
            initial = editingAlvo,
            onDismiss = { showAlvoDialog = false },
            onSave = { titulo, categoria, status, parametros ->
                viewModel.saveAlvo(
                    id = editingAlvo?.id ?: 0L,
                    criancaId = crianca.id,
                    titulo = titulo,
                    categoria = categoria,
                    status = status,
                    parametrosCsv = parametros
                )
                showAlvoDialog = false
            }
        )
    }
}

@Composable
fun SessaoHistoryCard(
    detalhada: SessaoDetalhada,
    onDelete: (() -> Unit)? = null,
    onTransformarDicaEmRotina: ((String) -> Unit)? = null
) {
    val bitmap = rememberLocalImageBitmap(detalhada.sessao.fotoUri)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = LudiColors.CardLight),
        border = BorderStroke(1.dp, LudiColors.BorderLight)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Sessão de ${detalhada.sessao.dataHora}", fontWeight = FontWeight.Bold, color = LudiColors.TextDark)
                    Text(
                        "Desempenho no 1º parâmetro: ${detalhada.taxaAcertoGeral}%",
                        color = LudiColors.CyanPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            detalhada.atividades.forEach { atv ->
                val mapa = atv.atividade.getContagensMap()
                val resumoParams = mapa.entries.joinToString(" • ") { "${it.key}: ${it.value}" }
                Surface(
                    color = Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            "${atv.tituloAlvo} (Total: ${atv.atividade.tentativas} tentativas)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = LudiColors.TextDark
                        )
                        if (resumoParams.isNotBlank()) {
                            Text(resumoParams, style = MaterialTheme.typography.labelSmall, color = LudiColors.TextMuted)
                        }
                    }
                }
            }

            if (detalhada.sessao.observacoesGerais.isNotBlank()) {
                Text(detalhada.sessao.observacoesGerais, style = MaterialTheme.typography.bodySmall, color = LudiColors.TextDark)
            }

            // Box de Dica Prática para os Pais + Ponte direta para Rotinas (1 toque)
            if (detalhada.sessao.dicaPraticaPais.isNotBlank()) {
                Surface(
                    color = LudiColors.PurpleLightBg,
                    border = BorderStroke(1.dp, LudiColors.PurpleBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = LudiColors.PurplePrimary, modifier = Modifier.size(16.dp))
                            Text(
                                "Dica prática para os pais",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = LudiColors.PurplePrimary
                            )
                        }
                        Text(
                            detalhada.sessao.dicaPraticaPais,
                            style = MaterialTheme.typography.bodySmall,
                            color = LudiColors.TextDark
                        )
                        if (onTransformarDicaEmRotina != null) {
                            OutlinedButton(
                                onClick = { onTransformarDicaEmRotina(detalhada.sessao.dicaPraticaPais) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, LudiColors.PurplePrimary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.PlaylistAdd, contentDescription = null, tint = LudiColors.PurplePrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Adicionar às Rotinas da Casa", color = LudiColors.PurplePrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Foto da sessão",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
        }
    }
}

@Composable
private fun AlvoFormDialog(
    initial: AlvoAbaEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var titulo by remember { mutableStateOf(initial?.titulo.orEmpty()) }
    var categoria by remember { mutableStateOf(initial?.categoria ?: "Comunicação") }
    var status by remember { mutableStateOf(initial?.status ?: "Em andamento") }
    var parametros by remember { mutableStateOf(initial?.parametrosCsv ?: "Independente, Com Ajuda, Não Fez") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nova Atividade ABA" else "Editar Atividade", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = titulo, onValueChange = { titulo = it }, label = { Text("Título (ex: Contato visual)") }, singleLine = true)
                OutlinedTextField(value = categoria, onValueChange = { categoria = it }, label = { Text("Categoria") }, singleLine = true)
                OutlinedTextField(value = status, onValueChange = { status = it }, label = { Text("Status") }, singleLine = true)
                OutlinedTextField(
                    value = parametros,
                    onValueChange = { parametros = it },
                    label = { Text("Parâmetros (separados por vírgula)") },
                    supportingText = { Text("O 1º parâmetro é contado como acerto principal.") },
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(titulo, categoria, status, parametros) }) { Text("Salvar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroSessaoScreen(
    atUser: UserEntity,
    crianca: CriancaEntity,
    viewModel: ClinicalViewModel,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val alvos by viewModel.alvos.collectAsState()
    val isGeneratingAi by viewModel.isGeneratingAi.collectAsState()

    val contagensPorAlvo = remember(alvos) {
        mutableStateMapOf<Long, MutableMap<String, Int>>().apply {
            alvos.forEach { alvo ->
                val map = mutableStateMapOf<String, Int>()
                alvo.getParametrosList().forEach { p -> map[p] = 0 }
                this[alvo.id] = map
            }
        }
    }

    var observacoes by remember { mutableStateOf("") }
    var dicaPratica by remember { mutableStateOf("") }
    var fotoPath by remember { mutableStateOf<String?>(null) }
    val previewBitmap = rememberLocalImageBitmap(fotoPath)

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            fotoPath = copyImageToInternalStorage(context, uri)
        }
    }

    Scaffold(
        containerColor = LudiColors.BgPage,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LudiColors.CardLight),
                title = {
                    Column {
                        Text("MÓDULO DA AT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = LudiColors.CyanPrimary)
                        Text("Registro Pós-Sessão • ${crianca.nome}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = LudiColors.TextDark)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !isGeneratingAi) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = LudiColors.AmberBg,
                border = BorderStroke(1.dp, LudiColors.AmberBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = Color(0xFFD97706))
                    Text(
                        "Ajuste os contadores de cada parâmetro. O total de tentativas é somado automaticamente.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LudiColors.AmberText
                    )
                }
            }

            if (alvos.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LudiColors.CardLight),
                    border = BorderStroke(1.dp, LudiColors.BorderLight)
                ) {
                    Text(
                        "Cadastre pelo menos uma atividade na aba 'Atividades' para usar os contadores.",
                        modifier = Modifier.padding(16.dp),
                        color = LudiColors.TextMuted
                    )
                }
            } else {
                alvos.forEachIndexed { index, alvo ->
                    val paramsMap = contagensPorAlvo[alvo.id]
                    val totalTentativas = paramsMap?.values?.sum() ?: 0

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = LudiColors.CardLight),
                        border = BorderStroke(1.dp, LudiColors.BorderLight)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${index + 1}. ${alvo.titulo}", fontWeight = FontWeight.Bold, color = LudiColors.TextDark, modifier = Modifier.weight(1f))
                                Surface(color = LudiColors.CyanLightBg, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        "Total: $totalTentativas",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = LudiColors.CyanPrimary
                                    )
                                }
                            }

                            alvo.getParametrosList().forEach { param ->
                                val count = paramsMap?.get(param) ?: 0
                                Surface(color = Color(0xFFF8FAFC), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(param, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = LudiColors.TextDark)
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            FilledTonalIconButton(
                                                onClick = { if (count > 0) paramsMap?.put(param, count - 1) },
                                                enabled = !isGeneratingAi,
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(Icons.Default.Remove, contentDescription = "Diminuir", modifier = Modifier.size(16.dp))
                                            }
                                            Text(
                                                count.toString(),
                                                fontWeight = FontWeight.Black,
                                                color = LudiColors.CyanPrimary,
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            FilledIconButton(
                                                onClick = { paramsMap?.put(param, count + 1) },
                                                enabled = !isGeneratingAi,
                                                colors = IconButtonDefaults.filledIconButtonColors(containerColor = LudiColors.CyanPrimary),
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = "Aumentar", tint = Color.White, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = observacoes,
                onValueChange = { observacoes = it },
                enabled = !isGeneratingAi,
                label = { Text("Observações gerais da sessão") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = LudiColors.CardLight, unfocusedContainerColor = LudiColors.CardLight),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = dicaPratica,
                onValueChange = { dicaPratica = it },
                enabled = !isGeneratingAi,
                label = { Text("Dica prática para os pais em casa (opcional)") },
                placeholder = { Text("Deixe em branco para a IA gerar automaticamente") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = LudiColors.CardLight, unfocusedContainerColor = LudiColors.CardLight),
                modifier = Modifier.fillMaxWidth()
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = LudiColors.CardLight),
                border = BorderStroke(1.dp, LudiColors.BorderLight)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap,
                            contentDescription = "Foto selecionada",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = LudiColors.TextMuted, modifier = Modifier.size(28.dp))
                        Text("Foto da Atividade / Arranjo da Mesa", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, color = LudiColors.TextDark)
                    }
                    OutlinedButton(
                        onClick = { photoPicker.launch("image/*") },
                        enabled = !isGeneratingAi
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (previewBitmap == null) "Selecionar Foto" else "Trocar Foto")
                    }
                }
            }

            Button(
                enabled = !isGeneratingAi,
                onClick = {
                    val listaAtividades = alvos.mapNotNull { alvo ->
                        val mapa = contagensPorAlvo[alvo.id]?.toMap() ?: emptyMap()
                        val total = mapa.values.sum()
                        if (total == 0) null
                        else {
                            val primeiroParam = alvo.getParametrosList().first()
                            val acertos = mapa[primeiroParam] ?: 0
                            AtividadeSessaoEntity(
                                sessaoId = 0L,
                                alvoId = alvo.id,
                                tentativas = total,
                                acertos = acertos,
                                contagensSerialized = AtividadeSessaoEntity.serializeContagens(mapa)
                            )
                        }
                    }
                    viewModel.saveSessao(
                        criancaId = crianca.id,
                        atId = atUser.id,
                        observacoesGerais = observacoes,
                        dicaPraticaPais = dicaPratica,
                        fotoUri = fotoPath,
                        atividades = listaAtividades,
                        onComplete = onSaved
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LudiColors.CyanPrimary),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (isGeneratingAi) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("GERANDO RESUMO COM IA...", fontWeight = FontWeight.ExtraBold)
                } else {
                    Text("SALVAR SESSÃO", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}