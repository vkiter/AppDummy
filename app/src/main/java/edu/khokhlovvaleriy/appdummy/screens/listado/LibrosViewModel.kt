package edu.khokhlovvaleriy.appdummy.screens.listado

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.khokhlovvaleriy.appdummy.AppDummyApplication
import edu.khokhlovvaleriy.appdummy.data.model.Libro
import edu.khokhlovvaleriy.appdummy.data.repository.LibrosRepository
import edu.khokhlovvaleriy.appdummy.data.repository.ResultadoSincronizacion
import edu.khokhlovvaleriy.appdummy.utils.ObservadorConectividad
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

sealed class LibrosEvento {
    data class MostrarSnackbar(val mensaje: String) : LibrosEvento()
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class LibrosViewModel(
    private val repository: LibrosRepository,
    observadorConectividad: ObservadorConectividad
) : ViewModel() {

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _autorSeleccionado = MutableStateFlow("Todos")
    val autorSeleccionado: StateFlow<String> = _autorSeleccionado.asStateFlow()

    val autores: StateFlow<List<String>> = repository.observarAutores()
        .map { listOf("Todos") + it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), listOf("Todos"))

    private val _eventos = MutableSharedFlow<LibrosEvento>(replay = 0, extraBufferCapacity = 1)
    val eventos: SharedFlow<LibrosEvento> = _eventos.asSharedFlow()

    private val _estaSincronizando = MutableStateFlow(false)
    val estaSincronizando: StateFlow<Boolean> = _estaSincronizando.asStateFlow()

    val hayConexion: StateFlow<Boolean> = observadorConectividad.hayConexion
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val ultimaSincronizacion: StateFlow<Long?> = repository.observarUltimaSincronizacion()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val uiState: StateFlow<LibrosUiState> = combine<List<Libro>, String, LibrosUiState>(
        _busqueda
            .debounce(300.milliseconds)
            .distinctUntilChanged()
            .flatMapLatest { texto ->
                if (texto.isBlank()) repository.observarLibros()
                else repository.observarPorTitulo(texto.trim())
            },
        _autorSeleccionado
    ) { libros, autor ->
        val filtrados = if (autor == "Todos") libros else libros.filter { it.autor == autor }
        LibrosUiState.Exito(filtrados)
    }
        .catch { error -> emit(LibrosUiState.Error(error.message ?: "Error al leer la base de datos")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LibrosUiState.Cargando
        )

    init {
        viewModelScope.launch {
            repository.insertarEjemplos()
            sincronizar(forzar = false)
        }
    }

    fun actualizarBusqueda(texto: String) {
        _busqueda.value = texto
    }

    fun actualizarAutorSeleccionado(autor: String) {
        _autorSeleccionado.value = autor
    }

    fun toggleFavorito(libro: Libro) {
        viewModelScope.launch {
            repository.toggleFavorito(libro.id)
            _eventos.emit(
                LibrosEvento.MostrarSnackbar(
                    if (libro.esFavorito) "\"${libro.titulo}\" eliminado de favoritos"
                    else "\"${libro.titulo}\" añadido a favoritos"
                )
            )
        }
    }

    fun toggleLeido(libro: Libro) {
        viewModelScope.launch {
            repository.toggleLeido(libro.id)
            _eventos.emit(
                LibrosEvento.MostrarSnackbar(
                    if (libro.leido) "\"${libro.titulo}\" marcado como no leído"
                    else "\"${libro.titulo}\" marcado como leído"
                )
            )
        }
    }

    fun sincronizar(forzar: Boolean = true) {
        if (_estaSincronizando.value) return

        viewModelScope.launch {
            if (!hayConexion.value) {
                if (forzar) {
                    _eventos.emit(
                        LibrosEvento.MostrarSnackbar("Sin conexión: se muestran los datos guardados.")
                    )
                }
                return@launch
            }

            _estaSincronizando.value = true
            try {
                val resultado = repository.sincronizarBiblioteca(forzar)
                if (forzar || resultado.comprobados > 0 || resultado.haFallado) {
                    _eventos.emit(LibrosEvento.MostrarSnackbar(mensajeDe(resultado)))
                }
            } finally {
                _estaSincronizando.value = false
            }
        }
    }

    private fun mensajeDe(resultado: ResultadoSincronizacion): String = when {
        resultado.haFallado -> resultado.error ?: "No se ha podido sincronizar."
        resultado.comprobados == 0 -> "La biblioteca ya está actualizada."
        resultado.actualizados == 0 -> "Comprobados ${resultado.comprobados} libros, sin cambios."
        else -> "Actualizados ${resultado.actualizados} de ${resultado.comprobados} libros."
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                ) as AppDummyApplication
                LibrosViewModel(
                    repository = app.container.librosRepository,
                    observadorConectividad = app.container.observadorConectividad
                )
            }
        }
    }
}