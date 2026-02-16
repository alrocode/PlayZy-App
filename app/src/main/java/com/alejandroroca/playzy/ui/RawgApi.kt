package com.alejandroroca.playzy.ui

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// lo que  devuelve la API
data class BusquedaJuegos(
    val results: List<ResultadoJuego>
)

data class ResultadoJuego(
    val id: Int,
    @SerializedName("name")
    val nombre: String,
    @SerializedName("background_image")
    val imagenPortada: String?, // Puede ser null si no tiene foto
    @SerializedName("released")
    val anioSalida: String?,
    @SerializedName("genres")
val generos: List<GeneroApi>?
)
data class GeneroApi(
    @SerializedName("name")
    val nombre: String
)

interface RawgApiService {
    @GET("games")
    suspend fun searchGames(
        @Query("key") apiKey: String,
        @Query("search") query: String,
        @Query("page_size") pageSize: Int = 6
    ): BusquedaJuegos
}

object RetrofitClient {
    private const val BASE_URL = "https://api.rawg.io/api/"

    // 1. Configuramos el "Portero" (Cliente) para enseñar el DNI
    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                // 👇 ESTO ES LO QUE EVITA EL BANEO 🚫
                .header("User-Agent", "PlayZyApp")
                .build()
            chain.proceed(request)
        }
        .build()

    // 2. Construimos Retrofit usando ese cliente
    val api: RawgApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client) // 👈 ¡Ojo! Le pasamos el cliente aquí
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RawgApiService::class.java)
    }
}

