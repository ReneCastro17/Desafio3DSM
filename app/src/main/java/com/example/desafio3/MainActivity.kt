package com.example.desafio3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.desafio3.data.local.AppDatabase
import com.example.desafio3.repository.AuthRepository
import com.example.desafio3.ui.screens.AuthScreen
import com.example.desafio3.ui.screens.CandidateHomeScreen
import com.example.desafio3.ui.screens.InterviewerHomeScreen
import com.example.desafio3.ui.screens.MyApplicationsScreen
import com.example.desafio3.viewmodel.ApplicationViewModel
import com.example.desafio3.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.runBlocking
import androidx.compose.foundation.layout.systemBarsPadding

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(this)
        val authRepository = AuthRepository(FirebaseAuth.getInstance(), database.userDao())
        val authViewModel = AuthViewModel(authRepository)
        // Instanciamos el nuevo ViewModel
        val applicationViewModel = ApplicationViewModel(database.applicationDao())

        val isUserLoggedIn = authRepository.isUserLoggedIn()
        var startDestination = "auth"

        if (isUserLoggedIn) {
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser != null) {
                runBlocking {
                    val userProfile = database.userDao().getUserById(currentUser.uid)
                    startDestination = if (userProfile?.rol == "ENTREVISTADOR") "home_interviewer" else "home_candidate"
                }
            }
        }

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.
                    fillMaxSize().
                    systemBarsPadding(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = startDestination) {

                        composable("auth") {
                            AuthScreen(
                                viewModel = authViewModel,
                                onAuthSuccess = { rol ->
                                    val destination = if (rol == "ENTREVISTADOR") "home_interviewer" else "home_candidate"
                                    navController.navigate(destination) {
                                        popUpTo("auth") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("home_candidate") {
                            CandidateHomeScreen(
                                applicationViewModel = applicationViewModel,
                                onNavigateToMyApplications = { navController.navigate("my_applications") },
                                onLogout = {
                                    authViewModel.logout()
                                    authRepository.logout()
                                    navController.navigate("auth") { popUpTo(0) }
                                }
                            )
                        }

                        composable("my_applications") {
                            MyApplicationsScreen(
                                applicationViewModel = applicationViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("home_interviewer") {
                            InterviewerHomeScreen(
                                applicationViewModel = applicationViewModel,
                                onLogout = {
                                    authViewModel.logout()
                                    authRepository.logout()
                                    navController.navigate("auth") { popUpTo(0) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}