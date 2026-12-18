package edu.khokhlovvaleriy.appdummy.screens.estadisticas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.khokhlovvaleriy.appdummy.AppDummyApplication
import edu.khokhlovvaleriy.appdummy.data.model.ConteoGrupo
import edu.khokhlovvaleriy.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class EstadisticasViewModel(
    private val repository: LibrosRepository
) : ViewModel() {

    private val agrupacion = MutableStateFlow(Agrupacion.DECADA)

    private val datosAgrupados: Flow<Pair<Agrupacion, List<ConteoGrupo>>> =
        agrupacion.flatMapLatest { actual ->
            val consulta = when (actual) {
                Agrupacion.DECADA -> repository.observarConteoPorDecada()
                Agrupacion.ESTADO -> repository.observarConteoPorEstado()
            }
            consulta.map { datos -> actual to datos }
        }

    val uiState: StateFlow<EstadisticasUiState> =
        combine(datosAgrupados, repository.observarTotalLibros()) { (actual, datos), total ->
            EstadisticasUiState(
                cargando = false,
                agrupacion = actual,
                datos = datos,
                totalLibros = total
            )
        }
            .catch { error ->
                emit(
                    EstadisticasUiState(
                        cargando = false,
                        error = error.message ?: "No se han podido calcular las estadísticas"
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = EstadisticasUiState()
            )

    fun seleccionarAgrupacion(nueva: Agrupacion) {
        agrupacion.value = nueva
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                ) as AppDummyApplication
                EstadisticasViewModel(app.container.librosRepository)
            }
        }
    }
}