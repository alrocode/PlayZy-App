package com.alejandroroca.playzy.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.alejandroroca.playzy.data.model.Juego
import com.alejandroroca.playzy.ui.ResultadoJuego
import com.alejandroroca.playzy.ui.RetrofitClient
import com.alejandroroca.playzy.ui.theme.DeepBlack
import com.alejandroroca.playzy.ui.theme.NeonGreen
import com.alejandroroca.playzy.ui.theme.NeonPurple
import com.alejandroroca.playzy.ui.theme.PlayZyTheme
import com.alejandroroca.playzy.ui.theme.SurfaceDark
import com.alejandroroca.playzy.ui.theme.TextWhite
import com.alejandroroca.playzy.ui.viewmodel.JuegoViewModel
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException


// 1. EL CEREBRO: Se encarga de Internet y Navegación
@Composable
fun AniadirJuegoScreen(navController: NavController, viewModel: JuegoViewModel) {
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<ResultadoJuego>>(emptyList()) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val API_KEY = "c7a42f0383764064b9757bf6d9083668"

    // Llamamos a la parte visual y le pasamos los datos y las funciones
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ){
        ContenidoAniadirJuego(
            searchQuery = searchQuery,
            searchResults = searchResults,
            onSearchChange = { searchQuery = it }, // 👇 Ahora solo cambia el texto, no busca
            onSearchExecute = { // 👇 ESTA ES LA FUNCIÓN NUEVA PARA EL ENTER
                if (searchQuery.length > 2) {
                    scope.launch {
                        try {
                            // 👇 PASAMOS pageSize = 7 (Asegúrate de que tu interfaz de Retrofit acepte este parámetro)
                            val response = RetrofitClient.api.searchGames(
                                apiKey = API_KEY, // ✅ 'apiKey' es el nombre real
                                query = searchQuery,
                                pageSize = 7
                            )
                            searchResults = response.results
                        } catch (e: Exception) {
                            if (e is CancellationException) return@launch
                            Toast.makeText(context, "Error de conexión 💀", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            onBackClick = { navController.popBackStack() },
            onGameClick = { gameApi ->
                val listaGeneros = gameApi.generos?.joinToString(", ") { it.nombre } ?: "Desconocido"
                val nuevoJuego = Juego(
                    titulo = gameApi.nombre,
                    imageUrl = gameApi.imagenPortada,
                    fechaSalida = gameApi.anioSalida,
                    estado = "Backlog", // Por defecto al backlog
                    id_usuario = viewModel.currentUserId, // Asignado a tu usuario
                    genero = listaGeneros,
                    descripcion = "Sinopsis no disponible. ¡Edítame para añadirla! ✍️"
                )

                // Guardamos y nos vamos
                viewModel.insertarJuego(nuevoJuego)
                Toast.makeText(context, "Guardado: ${gameApi.nombre}", Toast.LENGTH_SHORT).show()
                navController.popBackStack()
            }
        )
    }
}

// 2. EL MUSCULO (UI PURA): Solo pinta lo que le digan. ¡ESTE ES EL QUE SE PUEDE PREVISUALIZAR!
@Composable
fun ContenidoAniadirJuego(
    searchQuery: String,
    searchResults: List<ResultadoJuego>,
    onSearchChange: (String) -> Unit,
    onSearchExecute: () -> Unit,
    onBackClick: () -> Unit,
    onGameClick: (ResultadoJuego) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.88f) // 85% de altura
            .padding(16.dp)
            ,
        shape = RoundedCornerShape(24.dp),

        color = DeepBlack,
        border = androidx.compose.foundation.BorderStroke(1.dp, NeonPurple)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepBlack)
                .padding(16.dp)
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = TextWhite)
                }
                Text(
                    "Añadir Juego",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextWhite
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Barra de Búsqueda
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Busca (ej: Mario, Halo...)", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = NeonPurple) },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    imeAction = androidx.compose.ui.text.input.ImeAction.Search
                ),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                    onSearch = { onSearchExecute() } // Llama a la búsqueda
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonPurple,
                    unfocusedBorderColor = Color.Gray,
                    cursorColor = NeonPurple,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Lista de Resultados
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(searchResults) { game ->
                    CartaResultadoJuego(game) { onGameClick(game) }
                }
            }
        }
    }
}
@Composable
fun CartaResultadoJuego(game: ResultadoJuego, onClick: () -> Unit){
    Card (
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
        shape = RoundedCornerShape(12.dp)
    ){
        Row (
            modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically
        ){// foto internet
            AsyncImage(
                model = game.imagenPortada,
                contentDescription = null,
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight(),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = game.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextWhite,
                    maxLines = 1
                )
                Text(
                    text = game.anioSalida?.take(4) ?: "????", // Solo el año
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AniadirJuegoPreview() {
    PlayZyTheme { // Usa el tema de tu app
//        val juegosFalsos = listOf()
//            ResultadoJuego(1, "Elden Ring", "", "2022"),
//            ResultadoJuego(2, "Super Mario", "", "1985"),
//            ResultadoJuego(3, "GTA VI", "", "2025")
//        )

//        // Usamos el componente "Músculo" pasándole los datos falsos
//        ContenidoAniadirJuego(
//            searchQuery = "Elden",
//            searchResults = juegosFalsos,
//            onSearchChange = {},
//            onBackClick = {},
//            onGameClick = {},
//            onSearchExecute = {}
//        )
    }
}