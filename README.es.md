# IPTV Filter

IPTV Filter es una aplicación de consola escrita en Java 21 que lee canales solicitados desde un archivo CSV, los busca en una o varias listas M3U/M3U8 y genera:

- Una lista M3U filtrada con los canales encontrados.
- Un archivo CSV UTF-8 con los nombres de canales disponibles en las listas cargadas.
- Reportes en consola con coincidencias, canales faltantes, advertencias y rutas de salida.

El proyecto usa una estructura multi-proyecto de Gradle y sigue un diseño tipo MVC con interfaces para obtención de datos, análisis, comparación, repositorios y escritura de archivos.

## Estructura del proyecto

```text
iptv_filter/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/iptv_filter/
│       │   └── resources/application.yml
│       └── test/java/iptv_filter/
├── build.gradle
├── settings.gradle
└── gradlew
```

## Clases principales

| Clase | Responsabilidad |
|---|---|
| `iptv_filter.Main` | Punto de entrada y raíz de composición. Carga la configuración YAML, procesa los argumentos y conecta los componentes. |
| `IptvFilterController` | Controlador MVC que inicia el filtrado y envía el progreso y los reportes finales a la vista. |
| `IptvFilterService` | Fachada que coordina la carga del CSV, la resolución de fuentes, la obtención y análisis de listas, la búsqueda de canales y la exportación. |
| `CsvChannelRequestRepository` | Lee los canales solicitados desde un recurso del classpath o desde un archivo CSV local. |
| `ReferencePlaylistSourceResolver` | Selecciona las fuentes M3U prioritarias según la región, categoría, fuente del CSV y `application.yml`. |
| `PlaylistFetcherFactory` | Crea un obtenedor con caché que admite URLs HTTP/HTTPS y archivos locales. |
| `M3uPlaylistParser` | Convierte el contenido M3U/M3U8 en objetos `M3uEntryDto`. |
| `CompositeChannelMatchingStrategy` | Aplica primero una búsqueda exacta y después una búsqueda normalizada. |
| `Utf8M3uPlaylistWriter` | Escribe la lista M3U filtrada. |
| `Utf8CsvAvailableChannelsWriter` | Escribe los nombres disponibles en un archivo CSV UTF-8. |
| `ConsoleFilterView` | Implementación de consola que muestra el progreso y el reporte de ejecución. |

Los registros DTO como `ChannelRequestDto`, `M3uEntryDto`, `FilterConfigDto` y `FilterReportDto` transportan datos entre las capas.

## Flujo de procesamiento

1. `Main` carga `application.yml`.
2. `CsvChannelRequestRepository` lee los nombres de canales solicitados.
3. `ReferencePlaylistSourceResolver` determina las fuentes M3U para cada canal.
4. `PlaylistFetcherFactory` descarga o lee cada lista mediante una caché.
5. `M3uPlaylistParser` extrae los metadatos y las URLs de transmisión.
6. `CompositeChannelMatchingStrategy` busca coincidencias exactas o normalizadas.
7. Los escritores generan la lista M3U filtrada y el CSV de canales disponibles.

## Requisitos

- Java 21
- Acceso a Internet cuando se utilizan fuentes HTTP/HTTPS

## Ejecución

En Linux o macOS:

```bash
./gradlew :app:run
```

En Windows:

```powershell
gradlew.bat :app:run
```

Argumentos disponibles:

```bash
./gradlew :app:run --args="--csv /ruta/a/canales.csv"
./gradlew :app:run --args="--output /ruta/a/lista_filtrada.m3u"
./gradlew :app:run --args="--source /ruta/a/lista_maestra.m3u"
```

Las opciones se pueden combinar. `-c`, `-o` y `-s` son abreviaturas de `--csv`, `--output` y `--source`.

Ejecutar las pruebas:

```bash
./gradlew test
```

## Configuración

La configuración predeterminada está en `app/src/main/resources/application.yml` y define:

- El recurso CSV de entrada predeterminado.
- Las rutas de salida de la M3U y del CSV de canales disponibles.
- Las URLs de las listas por región, idioma y categoría.

El CSV de entrada predeterminado usa estas columnas:

```text
Canal,Pais_Region,Categoria,Fuente_Lista_M3U,Notas
```
