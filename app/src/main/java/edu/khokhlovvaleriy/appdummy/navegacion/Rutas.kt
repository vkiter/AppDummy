package edu.khokhlovvaleriy.appdummy.navegacion

import kotlinx.serialization.Serializable

// ─── navegacion/Rutas.kt ───
@Serializable
data object Inicio

@Serializable
data object Listado

@Serializable
data class Detalle(val id: String)   // v3: el id de Room es un String

@Serializable
data object Favoritos

@Serializable
data object Permisos