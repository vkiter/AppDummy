# AppDummy · Reto final 1 — Reto E: Estadísticas con Canvas

**Alumno:** Valeriy Khokhlov · **NIA:** 10154580 · **DPG de partida:** DPG3 (Room v2)

## Qué se ha añadido
Pestaña *Estadísticas* en la barra inferior con un gráfico de barras dibujado con `Canvas`.
Agrupa los libros por década de publicación o por estado (leídos, pendientes, favoritos).
Un `FilterChip` cambia la agrupación con transición animada y las barras crecen al aparecer.
No cambia el esquema de la base de datos: sigue en la versión 2, sin migración.

## Arquitectura por capas
- **Datos:** `ConteoGrupo` (proyección). `LibrosDao` añade `contarLibros`, `contarPorDecada`
  (`GROUP BY year / 10`) y `contarPorEstado` (`UNION ALL`), todas devuelven `Flow`.
  `LocalDataSource` y `LibrosRepository` las exponen.
- **Utilidades:** `calcularEscalaEjeY()` es una función pura con test (`EscalaEjeYTest`).
- **UI:** `EstadisticasViewModel` (`flatMapLatest` + `combine` + `stateIn`),
  `EstadisticasUiState`, `Agrupacion`, `GraficoBarras` y `PantallaEstadisticas`.
- **Navegación:** ruta `@Serializable Estadisticas` y tercer elemento de la barra inferior.
- El repositorio llega al ViewModel desde `AppContainer`; el ViewModel no recibe `Context`.

## Dependencias y permisos
Ninguna dependencia ni permiso nuevo. Se usan Room, Compose Foundation (`Canvas`),
Compose Animation y Material Icons Extended, que ya estaban en el proyecto.

## Decisiones de diseño
1. **El recuento lo hace SQLite.** El DAO devuelve solo unas filas con el total ya calculado,
   en vez de cargar todos los libros y contarlos en Kotlin.
2. **La agrupación viaja junto a sus datos.** El ViewModel empareja `agrupacion to datos`,
   así nunca se pintan los datos de una agrupación con el chip de la otra.
3. **`contentKey` en `AnimatedContent`.** La transición solo salta al cambiar de agrupación;
   si llegan datos nuevos de la misma (al marcar un libro leído), solo se reanima el crecimiento.

## Alternativa descartada
Usar una librería de gráficos (Vico o MPAndroidChart). La descarté porque el reto pide `Canvas`
y dibujarlo a mano me deja controlar ejes, escala y animación.

## Limitaciones conocidas
- Con muchas décadas las etiquetas del eje X se recortan con «…» porque no hay scroll horizontal.
- Los libros sin año no aparecen en la agrupación por década.
- Los textos de los estados («Leídos», «Pendientes»…) están en el SQL y no en `strings.xml`.