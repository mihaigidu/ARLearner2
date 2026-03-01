package com.codewithfk.arlearner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.codewithfk.arlearner.ui.navigation.PantallaAR
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlphabetScreen(controladorNavegacion: NavController) {
    val listaDeAlfabetos = listOf(
        "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M",
        "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z"
    )
    Column {
        Box(modifier = Modifier.height(60.dp)) {
            Text(text = "Alfabetos", fontSize = 24.sp, modifier = Modifier.align(Alignment.Center))
        }
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(
                    state = rememberScrollState()
                ),
            verticalArrangement = Arrangement.Center,
            horizontalArrangement = Arrangement.Center
        ) {
            listaDeAlfabetos.forEach { alfabeto ->
                ElementoAlfabeto(alfabeto = alfabeto) {
                    controladorNavegacion.navigate(PantallaAR(alfabeto))
                }
            }
        }
    }
}

@Composable
fun ElementoAlfabeto(alfabeto: String, alHacerClic: () -> Unit) {
    val color = remember(alfabeto) {
        generarColorClaroAleatorio()
    }
    Box(modifier = Modifier
        .padding(16.dp)
        .size(60.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(color)
        .clickable { alHacerClic() }) {
        Text(
            text = alfabeto,
            fontSize = 24.sp,
            modifier = Modifier.align(Alignment.Center),
            color = Color.Black
        )
    }
}

fun generarColorClaroAleatorio(): Color {
    val aleatorio = Random(System.currentTimeMillis())
    val rojo = aleatorio.nextInt(150, 256)
    val verde = aleatorio.nextInt(200, 256)
    val azul = aleatorio.nextInt(200, 256)
    return Color(rojo, verde, azul)
}
