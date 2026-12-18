package com.ludigrow.app.ui.clinical

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ludigrow.app.data.local.entity.CriancaEntity
import com.ludigrow.app.data.local.entity.RotinaEntity
import com.ludigrow.app.data.local.entity.UserEntity
import com.ludigrow.app.data.repository.SessaoDetalhada
import com.ludigrow.app.ui.theme.LudiColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaiHomeScreen(
    paiUser: UserEntity,
    viewModel: ClinicalViewModel,
    onLogout: () -> Unit
) {
    val criancas by viewModel.criancas.collectAsState()
    val selectedCrianca by viewModel.selectedCrianca.collectAsState()
    val sessoes by viewModel.sessoesDetalhadas.collectAsState()
    val evolucaoAlvos by viewModel.evolucaoAlvos.collectAsState()
    val rotinas by viewModel.rotinas.collectAsState()
    val mapaSensorial by viewModel.mapaSensorial.collectAsState()
    val feedback by viewModel.feedbackMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Sessões, 1=Rotinas, 2=Evolução, 3=Mapa
    var showRotinaDialog by remember { mutableStateOf(false) }
    var editingRotina by remember { mutableStateOf<RotinaEntity?>(null) }

    LaunchedEffect(paiUser.email) {
        viewModel.loadCriancasForPai(paiUser.email)
    }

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
                        Text(
                            "MÓDULO DOS PAIS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = LudiColors.PurplePrimary
                        )
                        Text(
                            selectedCrianca?.let { "Evolução de ${it.nome}" } ?: "Portal da Família",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = LudiColors.TextDark
                        )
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
            if (selectedTab == 1 && selectedCrianca != null) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingRotina = null
                        showRotinaDialog = true
                    },
                    containerColor = LudiColors.GreenPrimary,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Nova Rotina") }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (criancas.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = LudiColors.CardLight),
                    border = BorderStroke(1.dp, LudiColors.BorderLight)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.FamilyRestroom, contentDescription = null, tint = LudiColors.PurplePrimary, modifier = Modifier.size(36.dp))
                        Text("Nenhuma criança vinculada ainda", fontWeight = FontWeight.Bold, color = LudiColors.TextDark)
                        Text(
                            "Peça para a AT cadastrar a criança informando o seu e-mail: ${paiUser.email}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LudiColors.TextMuted
                        )
                    }
                }
            }
        } else {
            val criancaAtual = selectedCrianca ?: criancas.first()

            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (criancas.size > 1) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth().background(LudiColors.CardLight).padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(criancas, key = { it.id }) { c ->
                            FilterChip(
                                selected = c.id == criancaAtual.id,
                                onClick = { viewModel.selectCrianca(c) },
                                label = { Text(c.nome) }
                            )
                        }
                    }
                }

                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 8.dp,
                    containerColor = LudiColors.CardLight,
                    contentColor = if (selectedTab == 1) LudiColors.GreenPrimary else LudiColors.PurplePrimary
                ) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Sessões (${sessoes.size})") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Rotinas (${rotinas.size})") })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Evolução") })
                    Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Mapa (${mapaSensorial.size})") })
                }

                when (selectedTab) {
                    0 -> PaiSessoesTab(
                        crianca = criancaAtual,
                        sessoes = sessoes,
                        onTransformarDicaEmRotina = { dica ->
                            viewModel.transformarDicaEmRotina(criancaAtual.id, dica)
                        }
                    )

                    1 -> PaiRotinasTab(
                        rotinas = rotinas,
                        onEdit = { editingRotina = it; showRotinaDialog = true },
                        onDelete = { viewModel.deleteRotina(it) },
                        onToggleConcluida = { rotina, foto -> viewModel.toggleRotinaConcluida(rotina, foto) }
                    )

                    2 -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        EvolucaoGraficoSection(
                            sessoes = sessoes,
                            evolucaoAlvos = evolucaoAlvos,
                            accentColor = LudiColors.PurplePrimary
                        )
                    }

                    3 -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        MapaSensorialSection(
                            itens = mapaSensorial,
                            onAdd = { tipo, desc ->
                                viewModel.addItemMapaSensorial(
                                    criancaId = criancaAtual.id,
                                    tipo = tipo,
                                    descricao = desc,
                                    adicionadoPor = "Família (${paiUser.name})"
                                )
                            },
                            onDelete = { viewModel.deleteItemMapaSensorial(it) }
                        )
                    }
                }
            }
        }
    }

    if (showRotinaDialog && selectedCrianca != null) {
        RotinaFormDialog(
            initial = editingRotina,
            onDismiss = { showRotinaDialog = false },
            onSave = { titulo, descricao, horario ->
                viewModel.saveRotina(
                    id = editingRotina?.id ?: 0L,
                    criancaId = selectedCrianca!!.id,
                    titulo = titulo,
                    descricao = descricao,
                    horario = horario,
                    concluida = editingRotina?.concluida ?: false,
                    fotoEvidenciaUri = editingRotina?.fotoEvidenciaUri
                )
                showRotinaDialog = false
            }
        )
    }
}

@Composable
private fun PaiSessoesTab(
    crianca: CriancaEntity,
    sessoes: List<SessaoDetalhada>,
    onTransformarDicaEmRotina: (String) -> Unit
) {
    val datasDisponiveis = remember(sessoes) {
        sessoes.map { it.sessao.dataApenas }.distinct()
    }
    var dataSelecionada by remember(datasDisponiveis) {
        mutableStateOf<String?>(datasDisponiveis.firstOrNull())
    }

    val sessoesFiltradas = remember(sessoes, dataSelecionada) {
        if (dataSelecionada == null) sessoes
        else sessoes.filter { it.sessao.dataApenas == dataSelecionada }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = LudiColors.PurpleLightBg,
                border = BorderStroke(1.dp, LudiColors.PurpleBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(crianca.nome, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = LudiColors.TextDark)
                        Text("Nível de suporte: ${crianca.nivelSuporte}", style = MaterialTheme.typography.bodySmall, color = LudiColors.PurplePrimary)
                    }
                    Surface(color = Color.White, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, LudiColors.PurpleBorder)) {
                        Text(
                            "${sessoes.size} sessões",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = LudiColors.PurplePrimary
                        )
                    }
                }
            }
        }

        if (datasDisponiveis.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "SELECIONE A DATA DA SESSÃO",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = LudiColors.TextMuted
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = dataSelecionada == null,
                                onClick = { dataSelecionada = null },
                                label = { Text("Todas") }
                            )
                        }
                        items(datasDisponiveis) { data ->
                            FilterChip(
                                selected = dataSelecionada == data,
                                onClick = { dataSelecionada = data },
                                label = { Text(data) }
                            )
                        }
                    }
                }
            }
        }

        if (sessoesFiltradas.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = LudiColors.CardLight),
                    border = BorderStroke(1.dp, LudiColors.BorderLight)
                ) {
                    Text(
                        "Nenhuma sessão registrada pela AT para esta data.",
                        modifier = Modifier.padding(20.dp),
                        color = LudiColors.TextMuted
                    )
                }
            }
        } else {
            items(sessoesFiltradas, key = { it.sessao.id }) { detalhada ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (detalhada.sessao.resumoEmpaticoIa.isNotBlank()) {
                        Surface(
                            color = LudiColors.PurpleLightBg,
                            border = BorderStroke(1.dp, LudiColors.PurpleBorder),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = LudiColors.PurplePrimary, modifier = Modifier.size(16.dp))
                                    Text("Resumo Acessível (IA)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, color = LudiColors.PurplePrimary)
                                }
                                Text(detalhada.sessao.resumoEmpaticoIa, style = MaterialTheme.typography.bodySmall, color = LudiColors.TextDark)
                            }
                        }
                    }

                    SessaoHistoryCard(
                        detalhada = detalhada,
                        onDelete = null,
                        onTransformarDicaEmRotina = onTransformarDicaEmRotina
                    )
                }
            }
        }
    }
}

@Composable
private fun PaiRotinasTab(
    rotinas: List<RotinaEntity>,
    onEdit: (RotinaEntity) -> Unit,
    onDelete: (RotinaEntity) -> Unit,
    onToggleConcluida: (RotinaEntity, String?) -> Unit
) {
    val context = LocalContext.current
    var rotinaParaFoto by remember { mutableStateOf<RotinaEntity?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val alvo = rotinaParaFoto
        if (uri != null && alvo != null) {
            val path = copyImageToInternalStorage(context, uri)
            if (path != null) {
                onToggleConcluida(alvo.copy(concluida = false), path)
            }
        }
        rotinaParaFoto = null
    }

    if (rotinas.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                "Nenhuma rotina cadastrada ainda. Toque em 'Nova Rotina' ou adicione direto de uma dica da sessão.",
                color = LudiColors.TextMuted
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(rotinas, key = { it.id }) { rotina ->
                val bitmap = rememberLocalImageBitmap(rotina.fotoEvidenciaUri)
                val borderColor = if (rotina.concluida) LudiColors.GreenPrimary else LudiColors.BorderLight

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = LudiColors.CardLight),
                    border = BorderStroke(if (rotina.concluida) 1.5.dp else 1.dp, borderColor)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onToggleConcluida(rotina, rotina.fotoEvidenciaUri) }) {
                                Icon(
                                    imageVector = if (rotina.concluida) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = "Concluir rotina",
                                    tint = if (rotina.concluida) LudiColors.GreenPrimary else LudiColors.TextMuted
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rotina.titulo, fontWeight = FontWeight.Bold, color = LudiColors.TextDark)
                                Text(
                                    "${rotina.horario}${if (rotina.descricao.isNotBlank()) " • ${rotina.descricao}" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LudiColors.TextMuted
                                )
                            }
                            IconButton(onClick = { onEdit(rotina) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = LudiColors.TextMuted)
                            }
                            IconButton(onClick = { onDelete(rotina) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap,
                                contentDescription = "Foto da rotina",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(12.dp))
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                rotinaParaFoto = rotina
                                photoPicker.launch("image/*")
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (bitmap == null) "Enviar Foto de Evidência" else "Trocar Foto")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RotinaFormDialog(
    initial: RotinaEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var titulo by remember { mutableStateOf(initial?.titulo.orEmpty()) }
    var descricao by remember { mutableStateOf(initial?.descricao.orEmpty()) }
    var horario by remember { mutableStateOf(initial?.horario ?: "13:00") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nova Rotina da Casa" else "Editar Rotina", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = titulo, onValueChange = { titulo = it }, label = { Text("Título (ex: Escovar os dentes)") }, singleLine = true)
                OutlinedTextField(value = descricao, onValueChange = { descricao = it }, label = { Text("Descrição / Meta") }, singleLine = true)
                OutlinedTextField(value = horario, onValueChange = { horario = it }, label = { Text("Horário (ex: 13:00)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(titulo, descricao, horario) }) { Text("Salvar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}