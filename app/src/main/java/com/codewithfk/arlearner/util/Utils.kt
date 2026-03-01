package com.codewithfk.arlearner.util

import androidx.compose.ui.graphics.Color
import com.google.android.filament.Engine
import com.google.ar.core.Anchor
import io.github.sceneview.ar.node.AnchorNode
import io.github.sceneview.loaders.MaterialLoader
import io.github.sceneview.loaders.ModelLoader
import io.github.sceneview.model.ModelInstance
import io.github.sceneview.node.CubeNode
import io.github.sceneview.node.ModelNode

object Utils {
    val alfabetos = mapOf(
        "A" to "apple.glb",
        "B" to "ball.glb",
        "C" to "cat.glb",
        "D" to "dog.glb",
        "E" to "elephant.glb",
        "F" to "fox.glb",
        "G" to "goat.glb",
        "H" to "hen.glb",
        "I" to "icecream.glb",
        "J" to "jug.glb",
        "K" to "kite.glb",
        "L" to "lion.glb",
        "M" to "monkey.glb",
        "N" to "nest.glb",
        "O" to "owl.glb",
        "P" to "parrot.glb",
        "Q" to "quail.glb",
        "R" to "rat.glb",
        "S" to "ship.glb",
        "T" to "telephone.glb",
        "U" to "umbrella.glb",
        "V" to "van.glb",
        "W" to "watch.glb",
        "X" to "xylophone.glb",
        "Y" to "yacht.glb",
        "Z" to "zebra.glb"
    )


    fun obtenerModeloParaAlfabeto(alfabeto: String): String {
        val nombreModelo = alfabetos[alfabeto] ?: error("Modelo no encontrado")
        return "models/$nombreModelo"
    }

    fun crearNodoAncla(
        motor: Engine,
        cargadorModelos: ModelLoader,
        cargadorMateriales: MaterialLoader,
        instanciaModelo: MutableList<ModelInstance>,
        ancla: Anchor,
        modelo: String
    ): AnchorNode {
        val nodoAncla = AnchorNode(engine = motor, anchor = ancla)
        val nodoModelo = ModelNode(
            modelInstance = instanciaModelo.apply {
                if (isEmpty()) {
                    this += cargadorModelos.createInstancedModel(modelo, 10)
                }
            }.removeLast(),
            scaleToUnits = 0.2f
        ).apply {
            isEditable = true
        }
        val cajaDelimitadora = CubeNode(
            engine = motor,
            size = nodoModelo.extents,
            center = nodoModelo.center,
            materialInstance = cargadorMateriales.createColorInstance(Color.White)
        ).apply {
            isVisible = false
        }
        nodoModelo.addChildNode(cajaDelimitadora)
        nodoAncla.addChildNode(nodoModelo)
        listOf(nodoModelo, nodoAncla).forEach {
            it.onEditingChanged = { cambiosEdicion ->
                cajaDelimitadora.isVisible = cambiosEdicion.isNotEmpty()
            }
        }
        return nodoAncla

    }

    fun modeloAleatorio(): Pair<String, String> {
        val indiceAleatorio = (0 until alfabetos.size).random()
        val alfabeto = alfabetos.keys.elementAt(indiceAleatorio)
        return Pair(alfabeto, obtenerModeloParaAlfabeto(alfabeto))
    }
}