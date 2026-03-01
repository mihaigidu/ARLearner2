package com.codewithfk.arlearner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.codewithfk.arlearner.ui.navigation.PantallaAR
import com.codewithfk.arlearner.ui.navigation.PantallaAlfabeto
import com.codewithfk.arlearner.ui.navigation.PantallaInicio
import com.codewithfk.arlearner.ui.navigation.PantallaCuestionario
import com.codewithfk.arlearner.ui.screens.ARScreen
import com.codewithfk.arlearner.ui.screens.AlphabetScreen
import com.codewithfk.arlearner.ui.screens.HomeScreen
import com.codewithfk.arlearner.ui.screens.QuizScreen
import com.codewithfk.arlearner.ui.theme.ARLearnerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ARLearnerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { rellenoInterno ->
                    val controladorNavegacion = rememberNavController()
                    NavHost(
                        navController = controladorNavegacion,
                        startDestination = PantallaInicio,
                        modifier = Modifier.padding(rellenoInterno)
                    ) {
                        composable<PantallaInicio> {
                            HomeScreen(controladorNavegacion)
                        }
                        composable<PantallaAR> {
                            val alfabeto = it.toRoute<PantallaAR>().modelo
                            ARScreen(controladorNavegacion, alfabeto)
                        }
                        composable<PantallaAlfabeto> {
                            AlphabetScreen(controladorNavegacion)
                        }
                        composable<PantallaCuestionario> {
                            QuizScreen(controladorNavegacion)
                        }
                    }
                }
            }
        }
    }
}
