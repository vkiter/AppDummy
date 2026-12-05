# AppDummy v3 — G-APPDUMMY-V3
Valeriy Khokhlov · NIA: 10154580

## Qué hace
Biblioteca personal de libros. Los libros se guardan en una base de datos Room, se
buscan en la API de Open Library (por título o por ISBN) con Retrofit2 y la app funciona
sin conexión: siempre muestra lo guardado y sincroniza con la API cuando hay red.

## Arquitectura
UI (Compose) ↔ ViewModel ↔ LibrosRepository ↔ LocalDataSource  ↔ Room (LibrosDao)
↔ RemoteDataSource ↔ Retrofit (OpenLibraryApiService)
- Libro: entidad de Room (tabla libros).
- LibrosDao / AppDatabase: consultas SQL y base de datos (instancia única).
- LocalDataSource: única clase que usa el DAO.
- RemoteDataSource: única clase que usa Retrofit; convierte los DTO en Libro.
- LibrosRepository: une las dos fuentes; la red devuelve Result y solo actualiza Room.
- AppContainer: crea base de datos, fuentes, repositorio y observador de red (by lazy).
- ObservadorConectividad: Flow<Boolean> con el estado de la red.
- ViewModels: convierten los Flow de Room en StateFlow con stateIn.

## Dependencias añadidas
| Librería | Para qué |
|---|---|
| Room (runtime, ktx, compiler con KSP) + plugin de Room | Base de datos local y esquema exportado |
| Gson | TypeConverter y conversión del JSON de la API |
| Retrofit + converter-gson | Llamadas a la API de Open Library |
| OkHttp + logging-interceptor | Cliente HTTP, User-Agent, timeouts y log en Logcat |

## Permisos declarados
| Permiso | Por qué es necesario |
|---|---|
| INTERNET | Consultar Open Library y descargar las portadas |
| ACCESS_NETWORK_STATE | Saber si hay conexión para mostrar el banner |
| CAMERA | Pantalla de permisos de la v1 |

## Base de datos
Una tabla, libros (id, titulo, autor, year, isbn, cover, es_favorito, leido, actualizado_en).
Versión actual: 2. En la versión 2 se añadió la columna actualizado_en.
Estrategia: fallbackToDestructiveMigration. Al cambiar de versión, Room borra las tablas y
las crea de nuevo: se pierden los libros, favoritos y leídos guardados, y la app vuelve a
cargar los 5 libros de ejemplo. Los esquemas 1.json y 2.json están en app/schemas.

## Decisiones propias
1. La primera vez se cargan 5 libros de ejemplo con insertarIgnorando: si ya existen no se
   tocan, así no se pierden los favoritos al abrir la app otra vez.
2. Los autores de los chips se leen de Room con un Flow, y el filtro por autor se combina
   con la búsqueda SQL mediante combine en el ViewModel.
3. Al guardar un libro se usa upsertConservandoFavorito: si el libro ya estaba en la
   biblioteca, se actualizan sus datos sin perder el favorito ni el leído.

## Limitaciones conocidas
- Al cambiar de versión de la base de datos se pierden los datos; con más tiempo
  escribiría una Migration que añadiera la columna sin borrar nada.
- Cada sincronización revisa como máximo 20 libros, con una pausa de 1,1 s entre peticiones.
- Los libros añadidos a mano sin ISBN nunca se sincronizan.
- El filtro por autor se aplica en memoria; solo la búsqueda por título se hace en SQL.