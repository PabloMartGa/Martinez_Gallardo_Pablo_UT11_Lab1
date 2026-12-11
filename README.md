# Archivos de Minas Tirith: Consulta de Exploradores

Laboratorio de la UT11 (Web Services) del módulo PMDM, 2º DAM, IES Alfonso X el Sabio.

App Android en Kotlin que consulta los "archivos de Gondor" a través de una API REST. El usuario escribe un número de registro (1 a 10), pulsa **Consultar Archivo** y la app muestra los datos del explorador con su retrato.

## Qué hace

- Pide un número del 1 al 10 y lo valida.
- Hace un GET a `https://jsonplaceholder.typicode.com/users/{id}` con Retrofit.
- Gson convierte el JSON en la data class `ExploradorDto` (incluye los objetos anidados `address` y `company`).
- Muestra nombre, alias, correo, ciudad y fortaleza.
- Carga la foto con Picasso desde `https://picsum.photos/id/{10 + id}/500/350`.
- Enseña un `ProgressBar` solo mientras dura la petición y bloquea el botón.
- Si no hay red (Modo Avión) o el servidor falla, muestra un mensaje y la app no se cierra.

## Archivos

| Archivo | Para qué sirve |
|---|---|
| `AndroidManifest.xml` | Permisos `INTERNET` y `ACCESS_NETWORK_STATE` |
| `ExploradorDto.kt` | Data classes con `@SerializedName` (también `address` y `company`) |
| `MinasTirithApi.kt` | Interfaz Retrofit con `@GET` y `@Path` |
| `RetrofitClient.kt` | Singleton que crea Retrofit con `GsonConverterFactory` |
| `MainActivity.kt` | Lógica: validar, comprobar red, llamar a la API, mostrar datos y errores |
| `activity_main.xml` | Pantalla |
| `strings.xml` | Textos de la pantalla |

## Cómo probarlo

1. Crear un proyecto **Empty Views Activity** llamado `MinasTirith` (paquete `es.iesalfonsox.minastirith`).
2. Copiar los archivos: los `.kt` junto a la `MainActivity` original, `activity_main.xml` en `res/layout`, `strings.xml` en `res/values` y `AndroidManifest.xml` en `app/src/main`.
3. Añadir en `app/build.gradle.kts`, dentro de `dependencies`:

```kotlin
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
implementation("com.squareup.retrofit2:retrofit:2.11.0")
implementation("com.squareup.retrofit2:converter-gson:2.11.0")
implementation("com.squareup.picasso:picasso:2.8")
```

4. Sincronizar Gradle y ejecutar en el emulador.

## Cómo funciona (resumen)

1. Se valida el número (1 a 10) y se comprueba la red con `ConnectivityManager`.
2. `lifecycleScope.launch` lanza la corrutina; la llamada va dentro de `withContext(Dispatchers.IO)`, así no se bloquea el hilo principal.
3. Se comprueba `response.isSuccessful`. Si no lo es, se muestra un mensaje según el código (404, 4xx, 5xx).
4. Un `try / catch / finally` captura los errores de red y en el `finally` se oculta el `ProgressBar` y se vuelve a activar el botón.
5. Picasso carga la imagen con `placeholder`, `error`, `fit` y `centerCrop`.

## Prueba sin red (Modo Avión)

1. Ejecutar la app y consultar un registro (por ejemplo el 3): salen los datos y la foto.
2. Activar el Modo Avión en el emulador y volver a pulsar **Consultar Archivo**.
3. Resultado: sale el aviso de falta de conexión y la app sigue abierta.
