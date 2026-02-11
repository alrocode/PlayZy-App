package com.alejandroroca.playzy.ui


import android.os.Bundle
import androidx.activity.*
import androidx.activity.compose.*
import com.alejandroroca.playzy.ui.screens.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.*
import com.alejandroroca.playzy.ui.theme.DeepBlack
import com.alejandroroca.playzy.ui.theme.NeonGreen
import com.alejandroroca.playzy.ui.theme.PlayZyTheme
import com.alejandroroca.playzy.ui.theme.StatusGray
import com.alejandroroca.playzy.ui.theme.StatusYellow
import com.alejandroroca.playzy.ui.theme.TextWhite
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlayZyTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "login") {
                    composable("login") {
                        LoginScreen(
                            onLoginSuccess = {
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("home") {
                        MainScreen()
                    }

                }
            }
        }
    }
}

data class NavItem(val label: String, val icon: ImageVector, val page: Int)

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { 4 }, initialPage = 1)
    val scope = rememberCoroutineScope()
    //items de la barra nav
    val navItems = listOf(
        NavItem("Hall Of Fame", Icons.Outlined.EmojiEvents, 0),
        NavItem("Home", Icons.Filled.Home, 1),
        NavItem("Play Zone", Icons.Outlined.Timer, 2),
        NavItem("Perfil", Icons.Outlined.Person, 3)
    )
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,

        //barra inferior
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface

            ) {
                //recorremos la lista para los 4 botones
                navItems.forEach { item ->
                    val estaSeleccionado = pagerState.currentPage == item.page
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label, fontSize = 10.sp) },
                        selected = estaSeleccionado,
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(item.page) }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.background,
                            selectedTextColor = NeonGreen,
                            indicatorColor = NeonGreen,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        },
        //boton del mas flotante
        floatingActionButton = {
            if (pagerState.currentPage == 1) {
                FloatingActionButton(
                    onClick = {/*poner aqui la pantalla de añadir*/ },
                    containerColor = NeonGreen,
                    contentColor = DeepBlack
                ) {
                    Icon(Icons.Filled.Add, "Añadir Juego")
                }
            }
        }
    ) { innerPadding ->

        HorizontalPager(
            state = pagerState,
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { page ->
            when (page) {
                0 -> HallOfFameScreen()
                1 -> GameListScreen()
                2 -> PlayZoneScreen()
                3 -> ProfileScreen()
            }

        }

    }
}


data class Game(val title: String, val status: String, val color: Color)

//Pantalla MAIn
@Composable
fun GameListScreen() {
    //lista de juegos
    val games = listOf(
        Game("Elden Ring", "Playing", NeonGreen),
        Game("Cyberpunk 2077", "Backlog", StatusGray),
        Game("Hollow Knight", "Backlog", StatusGray),
        Game("God of War", "Playing", NeonGreen),
        Game("GTA VI", "Wishlist", StatusYellow),
        Game("Minecraft", "Backlog", StatusGray)
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {

        //CABECERA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Game Library",
                style = MaterialTheme.typography.headlineMedium, //tamaño grande
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            //boton tamaño
            IconButton(onClick = {}) {
                Icon(Icons.Default.OpenInFull, contentDescription = "Expand", tint = Color.Gray)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        //BARRA BUSQUEDA
        OutlinedTextField(
            value = "", //vacia de momento
            onValueChange = {},
            placeholder = { Text("Buscar juegos...", color = Color.Gray) },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = Color.Gray
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),

            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary, // borde morado al tocar
                unfocusedBorderColor = Color.Transparent // sin borde
            )

        )

        Spacer(modifier = Modifier.height(16.dp))

        //Filtros
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            //boton de tipos
            Button(

                onClick = {/*programacion del filtro*/ },
                modifier = Modifier.weight(1f), //mitad espacio
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(8.dp)

            ) {
                Icon(
                    Icons.Default.GridView,
                    contentDescription = null,

                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(
                    modifier = Modifier.width(8.dp)
                )
                Text("Muy Básico", color = MaterialTheme.colorScheme.onSurface)
            }
            //boton de ordenar
            Button(
                onClick = {},
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    Icons.Default.Sort,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ordenar", color = MaterialTheme.colorScheme.onSurface)
            }


        }
        Spacer(modifier = Modifier.height(16.dp))
        // PArte de los juegos
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(games) { game ->
                CartaJuegoHome(game)
            }
        }
    }
}

//cada juego
@Composable
fun CartaJuegoHome(game: Game) {
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .height(220.dp)
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {

        Box(modifier = Modifier.fillMaxSize()) {
            //imagen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.DarkGray)
            ) {
                Icon(
                    Icons.Default.Gamepad,
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(64.dp),
                    tint = DeepBlack.copy(alpha = 0.5f)
                )
            }


            //etiqueta de estado
            Surface(
                color = game.color, // Color dinámico (verde, amarillo, gris)
                shape = RoundedCornerShape(bottomStart = 8.dp), // Esquina redondeada
                modifier = Modifier.align(Alignment.TopEnd) // Arriba a la derecha
            ) {
                Text(
                    text = game.status,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = DeepBlack, // Texto negro para contraste
                    fontWeight = FontWeight.Bold
                )
            }

            //El titulo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter) // Pegado abajo
                    // Gradiente negro transparente para que se lea el texto sobre la foto
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, DeepBlack)
                        )
                    )
                    .padding(12.dp)
            ) {
                Text(
                    text = game.title,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1 // Si es muy largo, corta con "..."
                )
            }
        }
    }
}

data class JuegoCompletado(
    val titulo: String,
    val categoria: String
)

val categorias = listOf(
    "Favoritos",
    "Obra maestra",
    "Top",
    "Good",
    "Mid",
    "Malo",
    "Injugable",
    "Sin categoría"
)
val juegosCompletadosTemp = listOf(
    JuegoCompletado("Elden Ring", "Obra maestra"),
    JuegoCompletado("The Witcher 3", "Obra maestra"),
    JuegoCompletado("God of War", "Top"),
    JuegoCompletado("Hades", "Top"),
    JuegoCompletado("Cyberpunk 2077", "Good"),
    JuegoCompletado("Stray", "Good")
)

@Composable
fun HallOfFameScreen() {
    val juegosPorCategoria = juegosCompletadosTemp.groupBy { it.categoria }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        //cabecera de hall of fame y boton ordenar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp),
        ) {

            Icon(
                imageVector = Icons.Outlined.EmojiEvents,
                contentDescription = null,
                tint = StatusYellow, // Color dorado
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Hall of Fame",
                style = MaterialTheme.typography.headlineMedium,
                color = StatusYellow,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f)) //lo manda a la derceha el bton
            IconButton(
                onClick = { /* Lógica para ordenar */ },
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = StatusYellow
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Sort,
                    contentDescription = "Ordenar",
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        //tarjeta juegos completados :
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Juegos completados:",
                    style = MaterialTheme.typography.titleLarge,
                    color = StatusYellow
                )
                Text(
                    text = "${juegosCompletadosTemp.size}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = StatusYellow,
                    fontWeight = FontWeight.Bold
                )
            }

        }
        //Filtros
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            item {
                FilterChip(
                    selected = true,
                    onClick = {/* Lógica de filtrado */ },
                    label = { Text("Todas") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StatusYellow,
                        selectedLabelColor = DeepBlack
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = true,
                        borderColor = StatusYellow,
                        selectedBorderColor = StatusYellow,
                        borderWidth = 1.dp,
                    )
                )
            }
            items(categorias) { categoria ->
                val contador = juegosPorCategoria[categoria]?.size ?: 0
                FilterChip(
                    selected = true,
                    onClick = {},
                    label = { Text("$categoria ($contador)") },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.Transparent,
                        labelColor = TextWhite
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = false,
                        borderColor = MaterialTheme.colorScheme.surface,
                        borderWidth = 1.dp
                    )
                )
            }

        }
        //lista de juegos hall of fame
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(categorias) { categoria ->
                val juegos = juegosPorCategoria[categoria]
                if (!juegos.isNullOrEmpty()) {
                    SeccionCategoria(categoria, juegos)
                }
            }
        }

    }
}

@Composable
fun SeccionCategoria(categoria: String, juegos: List<JuegoCompletado>) {
    Column {
        Text(
            text = categoria,
            style = MaterialTheme.typography.titleLarge,
            color = StatusYellow,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(juegos) { juego ->
                FichaJuegoCompletado(juego)
            }
        }
    }
}


@Composable
fun FichaJuegoCompletado(juego: JuegoCompletado) {
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .width(160.dp)
            .height(220.dp),
        border = BorderStroke(2.dp, StatusYellow),
        colors = CardDefaults.cardColors(containerColor = Color.Black)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.DarkGray)
            ) {
                Icon(
                    Icons.Default.Gamepad,
                    null,
                    Modifier
                        .align(Alignment.Center)
                        .size(48.dp),
                    tint = Color.White.copy(alpha = 0.2f)
                )
            }//porcentaje de arriba a la derecha
            Surface(
                color = StatusYellow,
                shape = RoundedCornerShape(bottomStart = 12.dp),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    "100%",
                    Modifier.padding(8.dp, 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = DeepBlack,
                    fontWeight = FontWeight.Bold
                )
            }//degradado
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                    .padding(8.dp)
            ) {//titulo
                Text(
                    juego.titulo,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    fontSize = 14.sp
                )
            }
        }
    }
}

//tercer pantalla de temporizador
@Composable
fun PlayZoneScreen() {
    // estados
    var tiempo by remember { mutableLongStateOf(0L) } // Tiempo en segundos
    var estaJugando by remember { mutableStateOf(false) }
    var juegoSeleccionado by remember { mutableStateOf("Ningún juego seleccionado") }

    //crono
    LaunchedEffect(estaJugando) {
        while (estaJugando) {
            kotlinx.coroutines.delay(1000L) //un seg
            tiempo++;
        }
    }
    //poner tiempo a 0
    val horas = tiempo / 3600
    val minutos = (tiempo % 3600) / 60
    val segundos = tiempo % 60
    val tiempoFormateado = String.format("%02d:%02d:%02d", horas, minutos, segundos)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        //titulo
        Text(
            text = "Zona de Juego",
            style = MaterialTheme.typography.headlineMedium,
            color = NeonGreen,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Trackea tu vicio",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(48.dp))
        //Cronometro visual
        Box(
            modifier = Modifier
                .border(2.dp, NeonGreen, RoundedCornerShape(16.dp))
                .padding(
                    vertical = 24.dp, horizontal = 48.dp
                )
        ){
            Text(
                text = tiempoFormateado,
                style = MaterialTheme.typography.displayLarge,
                color = NeonGreen,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        //tarjeta donde se selecciona el juego
        Card(
            onClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ){
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = juegoSeleccionado,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextWhite.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun ProfileScreen() {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Text("👤 Perfil", color = MaterialTheme.colorScheme.onBackground, fontSize = 24.sp)
    }
}


@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    PlayZyTheme { MainScreen() }
}


@Preview(showBackground = true)
@Composable
fun HallOfFamePreview() {
    PlayZyTheme { HallOfFameScreen() }
}

@Preview(showBackground = true)
@Composable
fun PlayZone() {
    PlayZyTheme { PlayZoneScreen() }
}