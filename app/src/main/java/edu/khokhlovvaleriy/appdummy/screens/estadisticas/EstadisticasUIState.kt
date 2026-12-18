package edu.khokhlovvaleriy.appdummy.screens.estadisticas

import edu.khokhlovvaleriy.appdummy.data.model.ConteoGrupo

data class EstadisticasUiState(
    val cargando: Boolean = true,
    val agrupacion: Agrupacion = Agrupacion.DECADA,
    val datos: List<ConteoGrupo> = emptyList(),
    val totalLibros: Int = 0,
    val error: String? = null
)