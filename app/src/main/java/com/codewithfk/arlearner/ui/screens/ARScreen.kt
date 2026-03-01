package com.codewithfk.arlearner.ui.screens

import android.view.MotionEvent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.codewithfk.arlearner.util.Utils
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.TrackingFailureReason
import io.github.sceneview.ar.ARScene
import io.github.sceneview.ar.arcore.createAnchorOrNull
import io.github.sceneview.ar.arcore.isValid
import io.github.sceneview.ar.rememberARCameraNode
import io.github.sceneview.model.ModelInstance
import io.github.sceneview.node.Node
import io.github.sceneview.rememberCollisionSystem
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import io.github.sceneview.rememberOnGestureListener
import io.github.sceneview.rememberView

@Composable
fun ARScreen(controladorNavegacion: NavController, modelo: String) {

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
        },
        sessionConfiguration = { sesion, config ->
            config.depthMode = when (sesion.isDepthModeSupported(Config.DepthMode.AUTOMATIC)) {
                true -> Config.DepthMode.AUTOMATIC
                else -> Config.DepthMode.DISABLED
            }
            config.lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
        },
        onGestureListener = rememberOnGestureListener(
            onSingleTapConfirmed = { e: MotionEvent, nodo: Node? ->
                if (nodo == null) {
                    val resultadoHitTest = cuadro.value?.hitTest(e.x, e.y)
                    resultadoHitTest?.firstOrNull {
                        it.isValid(
                            depthPoint = false,
                            point = false
                        )
                    }?.createAnchorOrNull()?.let {
                        val nodoModelo = Utils.crearNodoAncla(
                            motor = motor,
                            cargadorModelos = cargadorModelos,
                            cargadorMateriales = cargadorMateriales,
                            instanciaModelo = instanciaModelo,
                            ancla = it,
                            modelo = Utils.obtenerModeloParaAlfabeto(modelo)
                        )
                        nodosHijos += nodoModelo
                    }
                }
            }
        )

    )
}
