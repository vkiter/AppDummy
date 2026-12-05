package edu.khokhlovvaleriy.appdummy.screens.favoritos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.khokhlovvaleriy.appdummy.AppDummyApplication
import edu.khokhlovvaleriy.appdummy.data.model.Libro
import edu.khokhlovvaleriy.appdummy.data.repository.LibrosRepository
import edu.khokhlovvaleriy.appdummy.screens.listado.LibrosUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritosViewModel(
    private val repository: LibrosRepository
) : ViewModel() {

    val uiState: StateFlow<LibrosUiState> = repository.observarFavoritos()
        .map<List<Libro>, LibrosUiState> { libros -> LibrosUiState.Exito(libros) }
        .catch { error -> emit(LibrosUiState.Error(error.message ?: "Error al leer los favoritos")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LibrosUiState.Cargando
        )

    fun quitarFavorito(libro: Libro) {
        viewModelScope.launch { repository.toggleFavorito(libro.id) }
    }

    fun toggleLeido(libro: Libro) {
        viewModelScope.launch { repository.toggleLeido(libro.id) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                ) as AppDummyApplication
                FavoritosViewModel(app.container.librosRepository)
            }
        }
    }
}