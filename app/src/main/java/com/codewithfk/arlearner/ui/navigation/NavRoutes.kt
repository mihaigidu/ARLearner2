package com.codewithfk.arlearner.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object PantallaInicio

@Serializable
data class PantallaAR(val modelo: String)

@Serializable
object PantallaAlfabeto

@Serializable
object PantallaCuestionario