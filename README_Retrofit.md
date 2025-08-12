# Configuración de Retrofit para Peticiones HTTP

Este proyecto está configurado para hacer peticiones HTTP usando Retrofit. Aquí te explico cómo funciona y cómo puedes usarlo.

## Configuración Realizada

### 1. Dependencias Agregadas
- **Retrofit**: Cliente HTTP para Android
- **OkHttp**: Cliente HTTP subyacente
- **Gson**: Convertidor JSON
- **Logging Interceptor**: Para logs de las peticiones

### 2. Permisos
Se agregó el permiso de internet en `AndroidManifest.xml`:
```xml
<uses-permission android:name="android.permission.INTERNET" />
```

## Estructura del Código

### 1. Modelo de Datos (`ApiResponse.kt`)
```kotlin
data class ApiResponse(
    val id: Int,
    val title: String,
    val body: String,
    val userId: Int
)
```

### 2. Interfaz de la API (`ApiService.kt`)
```kotlin
interface ApiService {
    @GET("posts/{id}")
    suspend fun getPost(@Path("id") id: Int): ApiResponse
    
    @GET("posts")
    suspend fun getAllPosts(): List<ApiResponse>
    
    // Endpoint genérico para hacer GET a cualquier URL
    @GET
    suspend fun getFromUrl(@Url url: String): Response<ResponseBody>
}
```

### 3. Cliente Retrofit (`RetrofitClient.kt`)
Configuración del cliente con:
- URL base: `https://arcadia-viajes.com:3001/`
- Logging de peticiones
- Timeouts configurados
- Convertidor Gson
- DNS personalizado que mapea `arcadia-viajes.com` → `162.0.236.157`
- TrustManager personalizado para aceptar certificados SSL no confiables
- HostnameVerifier que acepta todos los hostnames

### 4. Repositorio (`ApiRepository.kt`)
Maneja las peticiones y el manejo de errores. Incluye métodos para:
- Obtener saludo de Arcadia Viajes API
- Obtener posts de JSONPlaceholder
- Hacer peticiones a URLs completas (como Google.com)

## Cómo Usar

### Hacer una Petición a Arcadia Viajes
```kotlin
val repository = ApiRepository()

// En una corrutina
val result = repository.getArcadiaGreeting()
result.onSuccess { response ->
    // Manejar respuesta exitosa
    println("Mensaje: ${response.message}")
}.onFailure { error ->
    // Manejar error
    println("Error: ${error.message}")
}
```

### Hacer una Petición Simple
```kotlin
val repository = ApiRepository()

// En una corrutina
val result = repository.getPost(1)
result.onSuccess { post ->
    // Manejar respuesta exitosa
    println("Título: ${post.title}")
}.onFailure { error ->
    // Manejar error
    println("Error: ${error.message}")
}
```

### Hacer una Petición para Obtener Todos los Posts
```kotlin
val result = repository.getAllPosts()
result.onSuccess { posts ->
    posts.forEach { post ->
        println("ID: ${post.id}, Título: ${post.title}")
    }
}.onFailure { error ->
    println("Error: ${error.message}")
}
```

### Hacer una Petición a una URL Completa (Google.com)
```kotlin
val response = repository.getGoogleHomePage()
if (response.isSuccessful) {
    val body = response.body()
    val text = body?.string() ?: "Sin contenido"
    println("Contenido de Google: ${text.take(200)}...")
} else {
    println("Error: ${response.code()}")
}
```

## Personalización

### Cambiar la URL Base
Modifica la constante `BASE_URL` en `RetrofitClient.kt`:
```kotlin
private const val BASE_URL = "https://tu-api.com/"
```

### Agregar Headers
En `RetrofitClient.kt`, puedes agregar interceptores:
```kotlin
private val okHttpClient = OkHttpClient.Builder()
    .addInterceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("Authorization", "Bearer tu-token")
            .build()
        chain.proceed(request)
    }
    .build()
```

### Agregar Nuevos Endpoints
En `ApiService.kt`, agrega nuevas funciones:
```kotlin
@POST("posts")
suspend fun createPost(@Body post: ApiResponse): ApiResponse

@PUT("posts/{id}")
suspend fun updatePost(@Path("id") id: Int, @Body post: ApiResponse): ApiResponse

@DELETE("posts/{id}")
suspend fun deletePost(@Path("id") id: Int)
```

## Ejemplo en la App

La aplicación muestra un ejemplo funcional que:
1. Hace una petición a la API de Arcadia Viajes
2. Muestra el saludo de la API
3. Hace una petición a la API de JSONPlaceholder
4. Obtiene una lista de posts
5. Muestra los primeros 5 posts en tarjetas
6. Hace una petición a Google.com y muestra el resultado
7. Maneja estados de carga y error

## Notas Importantes

- Todas las peticiones deben hacerse en corrutinas
- El manejo de errores es importante para una buena UX
- Los timeouts están configurados a 30 segundos
- El logging está habilitado para debugging

## Solución de Problemas de Conectividad

### Si tienes errores de "Unable to resolve host":

1. **Solución implementada**:
   - Se usa el dominio `arcadia-viajes.com:3001`
   - Mapeo manual de DNS en OkHttp para resolver `arcadia-viajes.com`
   - Fallback automático al dominio si falla la primera petición

### Si tienes errores de certificado SSL:

1. **Solución implementada**:
   - TrustManager personalizado que acepta todos los certificados SSL
   - HostnameVerifier que acepta todos los hostnames
   - Configuración SSL personalizada para desarrollo

2. **Verificar configuración de red del emulador**:
   - Asegúrate de que el emulador tenga acceso a internet
   - En Android Studio: Tools → AVD Manager → Edit → Show Advanced Settings → Emulated Performance → Graphics → Hardware

3. **Configuración de seguridad de red**:
   - El proyecto incluye `network_security_config.xml` para permitir tráfico HTTP
   - Se agregó `android:usesCleartextTraffic="true"` en el manifest
   - Dominio e IP agregados a la configuración de seguridad

4. **Modo de fallback**:
   - Si no hay internet, la app usa datos mock para demostrar que Retrofit funciona
   - Los datos mock se cargan automáticamente en caso de error de red

5. **Botones de prueba**:
   - "Probar Conectividad": Prueba todas las APIs
   - "Probar Solo Arcadia": Prueba específicamente la API de Arcadia Viajes

## API de Ejemplo

Este ejemplo usa JSONPlaceholder (https://jsonplaceholder.typicode.com/), una API gratuita para testing. Puedes cambiarla por tu propia API modificando la URL base y los modelos de datos.

