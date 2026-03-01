package com.codewithfk.arlearner.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.codewithfk.arlearner.util.Utils
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.Plane
import com.google.ar.core.TrackingFailureReason
import io.github.sceneview.ar.ARScene
import io.github.sceneview.ar.arcore.createAnchorOrNull
import io.github.sceneview.ar.arcore.getUpdatedPlanes
import io.github.sceneview.ar.rememberARCameraNode
import io.github.sceneview.model.ModelInstance
import io.github.sceneview.rememberCollisionSystem
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import io.github.sceneview.rememberView


@Composable
fun QuizScreen(controladorNavegacion: NavController) {
    val puntuacion = remember {
        mutableStateOf(0)
    }
    Box(modifier = Modifier.fillMaxSize()) {

        val modelo = remember {
            mutableStateOf(Utils.modeloAleatorio())
        }

        val motor = rememberEngine()
        val cargadorModelos = rememberModelLoader(engine = motor)
        val cargadorMateriales = rememberMaterialLoader(engine = motor)
        val nodoCamara = rememberARCameraNode(engine = motor)
        val nodosHijos = rememberNodes()
        val vista = rememberView(engine = motor)
        val sistemaColisiones = rememberCollisionSystem(view = vista)
        val renderizadorPlanos = remember {
            mutableStateOf(true)
        }
        val instanciaModelo = remember {
            mutableListOf<ModelInstance>()
        }
        val razonFalloSeguimiento = remember {
            mutableStateOf<TrackingFailureReason?>(null)
        }
        val cuadro = remember {
            mutableStateOf<Frame?>(null)
        }

        ARScene(
            modifier = Modifier.fillMaxSize(),
            childNodes = nodosHijos,
            engine = motor,
            view = vista,
            modelLoader = cargadorModelos,
            collisionSystem = sistemaColisiones,
            planeRenderer = renderizadorPlanos.value,
            cameraNode = nodoCamara,
            materialLoader = cargadorMateriales,
            onTrackingFailureChanged = {
                razonFalloSeguimiento.value = it
            },
            onSessionUpdated = { _, cuadroActualizado ->
                cuadro.value = cuadroActualizado
                if (nodosHijos.isEmpty()) {
                    cuadroActualizado.getUpdatedPlanes()
                        .firstOrNull { it.type == Plane.Type.HORIZONTAL_UPWARD_FACING }?.let {
                            it.createAnchorOrNull(it.centerPose)?.let { ancla ->
                                nodosHijos += Utils.crearNodoAncla(
                                    motor = motor,
                                    ancla = ancla,
                                    modelLoader = cargadorModelos,
                                    materialLoader = cargadorMateriales,
                                    modelInstance = instanciaModelo,
                                    modelo = modelo.value.second
                                )
                            }
                        }
                }
            },
            sessionConfiguration = { sesion, config ->
                config.depthMode = when (sesion.isDepthModeSupported(Config.DepthMode.AUTOMATIC)) {
                    true -> Config.DepthMode.AUTOMATIC
                    else -> Config.DepthMode.DISABLED
                }
                config.lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
            }
        )

        val listaDeRespuestas = remember {
            mutableStateOf(
                listOf(
                    Utils.alfabetos.keys.random(),
                    Utils.alfabetos.keys.random(),
                    modelo.value.first
                ).shuffled()
            )
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Cuestionario",
                modifier = Modifier.align(Alignment.Center),
                fontSize = 24.sp
            )
            Text(
                text = "Puntuación : ${puntuacion.value}",
                modifier = Modifier.align(Alignment.CenterEnd),
                fontSize = 24.sp
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listaDeRespuestas.value.forEach { alfabeto ->
                ElementoAlfabeto(alfabeto = alfabeto) {
                    if (modelo.value.first == alfabeto) {
                        puntuacion.value += 1
                        modelo.value = Utils.modeloAleatorio()
                        listaDeRespuestas.value = listOf(
                            Utils.alfabetos.keys.random(),
                            Utils.alfabetos.keys.random(),
                            modelo.value.first
                        ).shuffled()
                        nodosHijos.clear()
                        instanciaModelo.clear()
                        cuadro.value = null
                    }
                }
            }
        }

    }
}
