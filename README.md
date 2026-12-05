# AppDummy v2 — G-APPDUMMY-V2
Valeriy Khokhlov · NIA: 10154580

## Qué hace
Evolución de AppDummy a arquitectura MVVM (ViewModel + StateFlow) y a una sola Activity
con Navigation Compose. Incluye una bienvenida, un catálogo de libros con búsqueda, filtro
por autor, favoritos, leídos, compartir y Snackbar, una pantalla de detalle, una pantalla
de favoritos y la gestión del permiso de cámara.

## Arquitectura
- `data/`: modelo `Libro` y `LibrosRepository`, la única fuente de datos.
- `screens/`: cada pantalla con su ViewModel y su UiState (sealed class).
- `navegacion/`: rutas tipadas, `AppNavigation` (NavHost) y la barra inferior.

Flujo: Pantalla → evento → ViewModel → Repositorio → StateFlow → Pantalla.

## Grafo de navegación
- `Inicio` → `Listado` (Inicio se elimina de la pila con `popUpTo<Inicio> { inclusive = true }`)
- `Listado` ⇄ `Favoritos` (barra inferior)
- `Listado` / `Favoritos` → `Detalle(id)` (se vuelve con `navigateUp()`)
- `Listado` → `Permisos` (icono de cámara de la TopAppBar)

## Dependencias añadidas
| Librería | Para qué |
|---|---|
| lifecycle-viewmodel-compose / lifecycle-runtime-compose | ViewModel y `collectAsStateWithLifecycle()` |
| kotlinx-coroutines-android / kotlinx-coroutines-test | Corrutinas y tests de corrutinas |
| navigation-compose | NavHost y navegación entre pantallas |
| kotlinx-serialization-json + plugin de serialización | Rutas tipadas con `@Serializable` |

## Decisiones propias
1. **Un solo repositorio compartido** (`LibrosRepository.instancia`) que guarda los libros
   en un `StateFlow`. Así, un favorito marcado en el catálogo aparece al momento en Favoritos,
   y al revés.
2. **La búsqueda y el filtro por autor se calculan en el ViewModel** (`aplicarFiltros()`),
   no en la pantalla. La pantalla solo muestra la lista que recibe en el estado `Exito`.
3. **La barra inferior no recibe el `NavController`**: recibe el destino actual y un callback,
   de modo que solo `AppNavigation` conoce el NavController. Además, al cambiar de pestaña
   se usa `popUpTo<Listado>` en lugar de `findStartDestination()`, porque el destino inicial
   (`Inicio`) ya no está en la pila.

## Limitaciones conocidas
- Los datos son estáticos y están en memoria: los cambios se pierden al cerrar la app.
  En el Bloque 3 se guardarán con Room.
- La pantalla de detalle no se actualiza si el libro cambia mientras está abierta.
- En Favoritos no se muestra Snackbar al quitar un favorito o marcar un leído.