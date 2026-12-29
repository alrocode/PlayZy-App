package com.alejandroroca.playzy.ui

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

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

// MODELO DE CHEAPSHARK (PLAN B RESPALDO SI RAWG CAE)
data class JuegoRespaldoApi(
    @SerializedName("gameID") val id: String,
    @SerializedName("external") val titulo: String,
    @SerializedName("thumb") val miniatura: String?
)

interface BackupApiService {
    @GET("games")
    suspend fun searchBackupGames(
        @Query("title") query: String,
        @Query("limit") limit: Int = 6
    ): List<JuegoRespaldoApi>
}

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
    private const val BACKUP_URL = "https://www.cheapshark.com/api/1.0/"

    // enseñamos quienes somos
    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "PlayZyApp")
                .build()
            chain.proceed(request)
        }
        .build()


    val api: RawgApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RawgApiService::class.java)
    }
    // API secundaria automática por si RAWG da Error 522
    val backupApi: BackupApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BACKUP_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BackupApiService::class.java)
    }

}

