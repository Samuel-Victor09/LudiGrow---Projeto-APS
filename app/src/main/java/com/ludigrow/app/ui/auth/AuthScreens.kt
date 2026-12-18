package com.ludigrow.app.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ludigrow.app.data.local.entity.UserEntity
import com.ludigrow.app.domain.model.UserRole
import com.ludigrow.app.ui.theme.LudiColors

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: (UserEntity) -> Unit
) {
    val authState by viewModel.authState.collectAsState()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(authState) {
        if (authState is AuthState.Success) {
            val user = (authState as AuthState.Success).user
            viewModel.resetState()
            onLoginSuccess(user)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LudiColors.BgPage)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Logo LG em degradê igual ao protótipo
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        listOf(LudiColors.CyanPrimary, LudiColors.PurplePrimary)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("LG", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("LudiGrow", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = LudiColors.TextDark)
        Text("Acompanhamento Terapêutico ABA", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = LudiColors.CyanPrimary)

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = LudiColors.CardLight),
            border = BorderStroke(1.dp, LudiColors.BorderLight)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("ACESSE SUA CONTA", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = LudiColors.TextMuted)

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-mail") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Senha") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Mostrar senha"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (authState is AuthState.Error) {
                    Text(
                        text = (authState as AuthState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }

                Button(
                    onClick = { viewModel.login(email, password) },
                    enabled = authState !is AuthState.Loading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LudiColors.CyanPrimary),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (authState is AuthState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Text("ENTRAR NO SISTEMA", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Não tem uma conta?", style = MaterialTheme.typography.bodySmall, color = LudiColors.TextMuted)
        TextButton(onClick = {
            viewModel.resetState()
            onNavigateToRegister()
        }) {
            Text("Cadastre-se como AT ou Pai/Mãe →", color = LudiColors.CyanPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onRegisterSuccess: (UserEntity) -> Unit
) {
    val authState by viewModel.authState.collectAsState()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.AT) }

    LaunchedEffect(authState) {
        if (authState is AuthState.Success) {
            val user = (authState as AuthState.Success).user
            viewModel.resetState()
            onRegisterSuccess(user)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LudiColors.BgPage)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("NOVO USUÁRIO", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = LudiColors.CyanPrimary)
        Text("Criar Conta no LudiGrow", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = LudiColors.TextDark)

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = LudiColors.CardLight),
            border = BorderStroke(1.dp, LudiColors.BorderLight)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("TIPO DE PERFIL", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = LudiColors.TextMuted)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RoleOptionCard(
                        title = "Acompanhante (AT)",
                        icon = Icons.Default.MedicalServices,
                        selected = selectedRole == UserRole.AT,
                        accentColor = LudiColors.CyanPrimary,
                        bgColor = LudiColors.CyanLightBg,
                        onClick = { selectedRole = UserRole.AT },
                        modifier = Modifier.weight(1f)
                    )
                    RoleOptionCard(
                        title = "Pai / Responsável",
                        icon = Icons.Default.FamilyRestroom,
                        selected = selectedRole == UserRole.PAI,
                        accentColor = LudiColors.PurplePrimary,
                        bgColor = LudiColors.PurpleLightBg,
                        onClick = { selectedRole = UserRole.PAI },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome Completo") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-mail") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Senha (mín. 6 caracteres)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )

                if (authState is AuthState.Error) {
                    Text(
                        text = (authState as AuthState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = { viewModel.register(name, email, password, selectedRole) },
                    enabled = authState !is AuthState.Loading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedRole == UserRole.AT) LudiColors.CyanPrimary else LudiColors.PurplePrimary
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (authState is AuthState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Text("FINALIZAR CADASTRO", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = {
            viewModel.resetState()
            onNavigateBack()
        }) {
            Text("Já possui uma conta? Fazer Login", color = LudiColors.CyanPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun RoleOptionCard(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) bgColor else Color(0xFFF8FAFC),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accentColor else LudiColors.BorderLight)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) accentColor else LudiColors.TextMuted)
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) accentColor else LudiColors.TextMuted
            )
        }
    }
}