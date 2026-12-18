package com.ludigrow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ludigrow.app.data.local.entity.CriancaEntity
import com.ludigrow.app.data.local.entity.UserEntity
import com.ludigrow.app.data.repository.AuthRepository
import com.ludigrow.app.data.repository.ClinicalRepository
import com.ludigrow.app.domain.model.UserRole
import com.ludigrow.app.ui.auth.AuthViewModel
import com.ludigrow.app.ui.auth.LoginScreen
import com.ludigrow.app.ui.auth.RegisterScreen
import com.ludigrow.app.ui.clinical.*
import com.ludigrow.app.ui.theme.LudiGrowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as LudiGrowApplication
        val db = app.database
        val authRepository = AuthRepository(db.userDao())
        val clinicalRepository = ClinicalRepository(
            criancaDao = db.criancaDao(),
            alvoAbaDao = db.alvoAbaDao(),
            sessaoAbaDao = db.sessaoAbaDao(),
            rotinaDao = db.rotinaDao(),
            mapaSensorialDao = db.mapaSensorialDao()
        )
        setContent {
            LudiGrowTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory(authRepository))
                val clinicalViewModel: ClinicalViewModel = viewModel(factory = ClinicalViewModel.Factory(clinicalRepository))

                var loggedUser by remember { mutableStateOf<UserEntity?>(null) }
                var selectedCrianca by remember { mutableStateOf<CriancaEntity?>(null) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "login",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") {
                            LoginScreen(
                                viewModel = authViewModel,
                                onNavigateToRegister = { navController.navigate("register") },
                                onLoginSuccess = { user ->
                                    loggedUser = user
                                    val dest = if (user.role == UserRole.AT) "home_at" else "home_pai"
                                    navController.navigate(dest) {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("register") {
                            RegisterScreen(
                                viewModel = authViewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onRegisterSuccess = { user ->
                                    loggedUser = user
                                    val dest = if (user.role == UserRole.AT) "home_at" else "home_pai"
                                    navController.navigate(dest) {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("home_at") {
                            loggedUser?.let { at ->
                                AtHomeScreen(
                                    atUser = at,
                                    viewModel = clinicalViewModel,
                                    onOpenCrianca = { crianca ->
                                        selectedCrianca = crianca
                                        navController.navigate("crianca_detail")
                                    },
                                    onLogout = {
                                        loggedUser = null
                                        navController.navigate("login") { popUpTo(0) }
                                    }
                                )
                            }
                        }

                        composable("crianca_detail") {
                            val at = loggedUser
                            val crianca = selectedCrianca
                            if (at != null && crianca != null) {
                                CriancaDetailScreen(
                                    atUser = at,
                                    crianca = crianca,
                                    viewModel = clinicalViewModel,
                                    onOpenRegistroSessao = { navController.navigate("registro_sessao") },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable("registro_sessao") {
                            val at = loggedUser
                            val crianca = selectedCrianca
                            if (at != null && crianca != null) {
                                RegistroSessaoScreen(
                                    atUser = at,
                                    crianca = crianca,
                                    viewModel = clinicalViewModel,
                                    onSaved = { navController.popBackStack() },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable("home_pai") {
                            loggedUser?.let { pai ->
                                PaiHomeScreen(
                                    paiUser = pai,
                                    viewModel = clinicalViewModel,
                                    onLogout = {
                                        loggedUser = null
                                        navController.navigate("login") { popUpTo(0) }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}