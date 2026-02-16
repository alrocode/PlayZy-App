package com.alejandroroca.playzy.ui


import android.os.Bundle
import android.widget.Toast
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
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.material3.ListItemDefaults.contentColor
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.alejandroroca.playzy.data.bbdd.PlayZyBBDD
import com.alejandroroca.playzy.data.model.Juego
import com.alejandroroca.playzy.ui.theme.DeepBlack
import com.alejandroroca.playzy.ui.theme.NeonGreen
import com.alejandroroca.playzy.ui.theme.PlayZyTheme
import com.alejandroroca.playzy.ui.theme.StatusGray
import com.alejandroroca.playzy.ui.theme.StatusYellow
import com.alejandroroca.playzy.ui.theme.TextWhite
import kotlinx.coroutines.launch
import com.alejandroroca.playzy.ui.screens.AniadirJuegoScreen
import com.alejandroroca.playzy.ui.viewmodel.JuegoViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val database = PlayZyBBDD.getDatabase(this)
        val viewModel = JuegoViewModel(database.gameDao(), database.usuarioDao())
        setContent {
            PlayZyTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "login") {
                    composable("login") {
                        LoginScreen(
                            viewModel = viewModel,
                            onLoginSuccess = { userId ->
                                viewModel.currentUserId = userId
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onNavigateToRegister = {
                                // 👇 TE LLEVA AL REGISTRO
                                navController.navigate("registro")
                            }
                        )
                    }
                    composable("registro") {
                        RegistroScreen(
                            viewModel = viewModel,
                            onNavigateToLogin = {
                                // 👇 VUELVE AL LOGIN (Si ya tienes cuenta o acabas de registrarte)
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("home") {
                        MainScreen(navController, viewModel)
                    }

                    dialog(
                        "add_game",
                        dialogProperties = DialogProperties(
                            usePlatformDefaultWidth = false
                        )
                    ) {
                        AniadirJuegoScreen(navController, viewModel)

                    }

// DENTRO DEL NavHost
                    composable(
                        "detalle_juego/{juegoId}",
                        arguments = listOf(navArgument("juegoId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        // Recuperamos el ID que nos pasan
                        val juegoId = backStackEntry.arguments?.getInt("juegoId") ?: 0
                        // Llamamos a la pantalla nueva
                        DetalleJuegoScreen(navController, viewModel, juegoId)
                    }

                }
            }
        }
    }
}

data class NavItem(val label: String, val icon: ImageVector, val page: Int)

@Composable
fun MainScreen(
    navController: NavController,
    viewModel: JuegoViewModel,
    modifier: Modifier = Modifier
) {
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
                    onClick = { navController.navigate("add_game") },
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
                0 -> HallOfFameScreen(navController, viewModel)
                1 -> GameListScreen(navController, viewModel)
                2 -> PlayZoneScreen(viewModel)
                3 -> ProfileScreen(viewModel, navController)
            }

        }

    }
}


data class Game(
    val id: Int,
    val title: String,
    val status: String,
    val color: Color,
    val imageUrl: String?
)

//Pantalla MAIn
@Composable
fun GameListScreen(navController: NavController, viewModel: JuegoViewModel) {
    //lista de juegos
    val juegosList by viewModel.juegosActivos.collectAsState()
    var showRatingDialog by remember { mutableStateOf(false) }
    var selectedGameId by remember { mutableStateOf<Int?>(null) }
    var nota by remember { mutableFloatStateOf(5f) }

    // 👇 PEGAR ESTO JUSTO DEBAJO (LA VENTANA FLOTANTE)
    if (showRatingDialog && selectedGameId != null) {
        AlertDialog(
            onDismissRequest = { showRatingDialog = false },
            title = { Text("¡Juego Completado!", color = TextWhite) },
            text = {
                Column {
                    Text("Nota: ${nota.toInt()}/10", color = NeonGreen)
                    Slider(
                        value = nota,
                        onValueChange = { nota = it },
                        valueRange = 0f..10f,
                        steps = 9
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.completarJuegoConNota(selectedGameId!!, nota.toInt())
                    showRatingDialog = false
                }) { Text("CONFIRMAR", color = NeonGreen) }
            },
            containerColor = DeepBlack
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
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
            items(juegosList) { juegoBBDD ->
                val gameVisual = Game(
                    id = juegoBBDD.id,
                    title = juegoBBDD.titulo, // El título tal cual
                    status = juegoBBDD.estado, // El estado tal cual
                    imageUrl = juegoBBDD.imageUrl,
                    // Elegimos el color según el estado del juego
                    color = when (juegoBBDD.estado) {
                        "Playing" -> NeonGreen
                        "Completed" -> StatusYellow
                        else -> StatusGray // "Backlog" u otros
                    }
                )

                // Le pasamos el objeto convertido a la carta
                CartaJuegoHome(
                    game = gameVisual,
                    onClick = {
                        navController.navigate("detalle_juego/${juegoBBDD.id}")
                    },
                    onLongClick = {
                        selectedGameId = juegoBBDD.id
                        nota = 5f // Reseteamos el slider al medio
                        showRatingDialog = true
                    }
                )
            }
        }
    }
}

//cada juego
@Composable
fun CartaJuegoHome(game: Game, onClick: () -> Unit, onLongClick: () -> Unit) {
    var showMenu by remember { mutableStateOf(false) }

    val haptics = LocalHapticFeedback.current
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .height(220.dp)
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onClick()},
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress) // Vibración
                    showMenu = true // Enseñamos el menú
                }
            ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {

        Box(modifier = Modifier.fillMaxSize()) {
            //imagen
            if (game.imageUrl != null) {
                AsyncImage(
                    model = game.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop // Para que llene la carta
                )
            } else {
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
            }
            Surface(
                color = game.color,
                shape = RoundedCornerShape(bottomStart = 8.dp),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    game.status,
                    Modifier.padding(8.dp, 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = DeepBlack,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, DeepBlack)))
                    .padding(12.dp)
            ) {
                Text(game.title, color = TextWhite, fontWeight = FontWeight.Bold, maxLines = 1)
            }

            // 👇 EL MENÚ DESPLEGABLE OCULTO
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                modifier = Modifier
                    .background(DeepBlack)
                    .border(1.dp, NeonGreen, RoundedCornerShape(4.dp))
            ) {
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.EmojiEvents, null, tint = StatusYellow)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Marcar Completado 🏆", color = TextWhite)
                        }
                    },
                    onClick = {
                        onLongClick() // Ejecutamos la acción
                        showMenu = false
                    }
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


@Composable
fun HallOfFameScreen(navController: NavController, viewModel: JuegoViewModel) {
    // 👇 DATOS REALES DE LA BBDD
    val juegosCompletadosBBDD by viewModel.juegosCompletados.collectAsState()

    var categoriasSeleccionadas by remember { mutableStateOf<Set<String>>(emptySet()) }
    // Agrupamos los juegos por su categoría ("Obra maestra", "Top", etc.)
    // Si la categoría es null, lo ponemos en "Sin categoría"
    val juegosPorCategoria = juegosCompletadosBBDD.groupBy { it.categoria ?: "Sin categoría" }
// Definimos el orden manual para que salgan primero las obras maestras
    val todasCategorias =
        listOf("Obra maestra", "Top", "Good", "Mid", "Malo", "Injugable", "Sin categoría")

    val categoriasAMostrar = if (categoriasSeleccionadas.isEmpty()) {
        todasCategorias
    } else {
        todasCategorias.filter { it in categoriasSeleccionadas }
    }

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
                    text = "${juegosCompletadosBBDD.size}",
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
                val estaSeleccionado = categoriasSeleccionadas.isEmpty()
                FilterChip(
                    selected = estaSeleccionado,
                    onClick = {
                        // Si pulsas "Todas", vaciamos la lista de seleccionadas
                        categoriasSeleccionadas = emptySet()
                    },
                    label = { Text("Todas") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StatusYellow,
                        selectedLabelColor = DeepBlack,
                        containerColor = Color.Transparent,
                        labelColor = TextWhite
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = estaSeleccionado,
                        borderColor = if (estaSeleccionado) StatusYellow else MaterialTheme.colorScheme.surface,
                        borderWidth = 1.dp,
                    )
                )
            }
            // 2. CHIPS DE CATEGORÍAS
            items(todasCategorias) { categoria ->
                val contador = juegosPorCategoria[categoria]?.size ?: 0
                // Solo mostramos el chip si hay juegos en esa categoría (opcional, queda más limpio)
                if (contador > 0) {
                    val estaSeleccionado = categoria in categoriasSeleccionadas

                    FilterChip(
                        selected = estaSeleccionado,
                        onClick = {
                            categoriasSeleccionadas = if (estaSeleccionado) {
                                // Si ya estaba, la quitamos
                                categoriasSeleccionadas - categoria
                            } else {
                                // Si no estaba, la añadimos
                                categoriasSeleccionadas + categoria
                            }
                        },
                        label = { Text("$categoria ($contador)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StatusYellow,
                            selectedLabelColor = DeepBlack,
                            containerColor = Color.Transparent,
                            labelColor = TextWhite
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = estaSeleccionado,
                            borderColor = if (estaSeleccionado) StatusYellow else MaterialTheme.colorScheme.surface,
                            borderWidth = 1.dp
                        )
                    )
                }
            }

        }
        //lista de juegos hall of fame
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(categoriasAMostrar) { categoria ->
                val juegos = juegosPorCategoria[categoria]
                if (!juegos.isNullOrEmpty()) {
                    SeccionCategoria(categoria, juegos, navController)
                }
            }
        }

    }
}

@Composable
fun SeccionCategoria(categoria: String, juegos: List<Juego>, navController: NavController) {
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
                FichaJuegoCompletado(juego, onClick = {navController.navigate("detalle_juego/${juego.id}")})
            }
        }
    }
}


@Composable
fun FichaJuegoCompletado(juego: Juego, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .width(160.dp)
            .height(220.dp).clickable{onClick()},
        border = BorderStroke(2.dp, StatusYellow),
        colors = CardDefaults.cardColors(containerColor = Color.Black)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (juego.imageUrl != null) {
                AsyncImage(
                    model = juego.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Una sombrita para que se lea el texto
                Box(modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)))
            } else {
                // ESTO ES LO QUE YA TENÍAS (El fondo gris)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.DarkGray)
                ) {
                    Icon(
                        Icons.Default.Gamepad, null,
                        Modifier
                            .align(Alignment.Center)
                            .size(48.dp),
                        tint = Color.White.copy(alpha = 0.2f)
                    )
                }
            }//porcentaje de arriba a la derecha
            Surface(
                color = StatusYellow,
                shape = RoundedCornerShape(bottomStart = 12.dp),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                val textoNota = if (juego.nota != null) "${juego.nota}/10" else "Done"
                Text(
                    text = textoNota,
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
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayZoneScreen(viewModel: JuegoViewModel) {
    // estados
    var tiempoSeg by remember { mutableLongStateOf(0L) } // Tiempo en segundos
    var estaJugando by remember { mutableStateOf(false) }
    val juegosDisponibles by viewModel.juegosActivos.collectAsState()
    var juegoSeleccionado by remember { mutableStateOf<Juego?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current

    //crono
    LaunchedEffect(estaJugando) {
        if (estaJugando) {
            val inicio = System.currentTimeMillis()
            val tiempoAcumulado = tiempoSeg
            while (estaJugando) {
                delay(1000L)
                // Calculamos el tiempo real transcurrido para ser precisos
                tiempoSeg = tiempoAcumulado + (System.currentTimeMillis() - inicio) / 1000
            }
        }
    }
    //poner tiempo a 0
    val horas = tiempoSeg / 3600
    val minutos = (tiempoSeg % 3600) / 60
    val segundos = tiempoSeg % 60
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
        ) {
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
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = juegoSeleccionado?.titulo ?: "Ningún juego seleccionado",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextWhite
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // 4. BOTONES DE DECISIÓN (Random vs Manual)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Botón Random
            Button(
                onClick = {
                    if (juegosDisponibles.isNotEmpty()) {
                        juegoSeleccionado = juegosDisponibles.random()
                    } else {
                        Toast.makeText(context, "No hay juegos disponibles", Toast.LENGTH_SHORT)
                            .show()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary), // Morado
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Casino, contentDescription = null) // Icono dado
                Spacer(modifier = Modifier.width(8.dp))
                Text("Random")
            }

            // 2. BOTÓN MANUAL (CON EL MENÚ DESPLEGABLE INTEGRADO)
            Box(modifier = Modifier.weight(1f)) {
                OutlinedButton(
                    onClick = { showMenu = !showMenu }, // 👇 ¡ESTO ABRE EL MENÚ!
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextWhite),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.List, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Elegir")
                }

                // 👇 EL MENÚ OCULTO QUE APARECE AL PULSAR
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier
                        .background(DeepBlack)
                        .border(1.dp, NeonGreen, RoundedCornerShape(4.dp))
                ) {
                    if (juegosDisponibles.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("Lista vacía", color = Color.Gray) },
                            onClick = { showMenu = false }
                        )
                    } else {
                        juegosDisponibles.forEach { juego ->
                            DropdownMenuItem(
                                text = { Text(juego.titulo, color = TextWhite) },
                                onClick = {
                                    juegoSeleccionado = juego // Guardamos el juego
                                    showMenu = false // Cerramos el menú
                                }
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        if (!estaJugando && tiempoSeg == 0L) {
            Button(
                onClick = {
                    if (juegoSeleccionado != null) {
                        estaJugando = true
                    } else {
                        Toast.makeText(context, "Elige un juego primero", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    null,
                    tint = DeepBlack,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "EMPEZAR SESIÓN",
                    color = DeepBlack,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = { estaJugando = !estaJugando },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (estaJugando) Color(
                            0xFFFF9800
                        ) else NeonGreen
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        if (estaJugando) Icons.Default.Pause else Icons.Default.PlayArrow,
                        null,
                        tint = DeepBlack
                    )
                    Text(
                        if (estaJugando) "PAUSAR" else "SEGUIR",
                        color = DeepBlack,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = {
                        estaJugando = false
                        if (tiempoSeg < 60) {
                            // CASO < 1 MINUTO: Avisamos y NO llamamos a la BBDD
                            Toast.makeText(
                                context,
                                "Sesión descartada (mínimo 1 min para guardar) 🗑️",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            juegoSeleccionado?.let { juego ->
                                // GUARDAMOS EN BBDD
                                viewModel.finalizarSesion(juego.id, tiempoSeg)
                                Toast.makeText(context, "Guardado!", Toast.LENGTH_SHORT).show()
                            }
                        }
                        tiempoSeg = 0L
                        juegoSeleccionado = null
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4D4D)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Stop, null, tint = TextWhite)
                    Text("FINISH", color = TextWhite, fontWeight = FontWeight.Bold)
                }
            }
        }

    }
}

@Composable
fun ProfileScreen(
    viewModel: JuegoViewModel,
    navController: NavController
) {
    // 👇 OBTENEMOS DATOS REALES
    val usuario = viewModel.usuarioActivo
    val juegos by viewModel.juegosDelUsuario.collectAsState()
    val context = LocalContext.current
    // 👇 ESTADO PARA EL MENÚ DE LA FOTO
    var showMenu by remember { mutableStateOf(false) }
    var showBigImage by remember { mutableStateOf(false) }

    // 👇 CALCULAMOS ESTADÍSTICAS REALES
    val juegosCompletados = juegos.count { it.estado == "Completed" }
    val horasTotales = juegos.sumOf { it.horasJugadas.toDouble() }.toFloat()
    val horasBonitas = String.format("%.1f", horasTotales)

    // Un sistema de nivel inventado: 1 nivel por juego + 1 nivel cada 5 horas
    val nivelCalculado = juegos.size + (horasTotales / 5)
    // 👇 EL LANZADOR DE LA GALERÍA (La magia de Google)
    val launcher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            // Cuando el usuario elige foto, nos da una URI
            if (uri != null) {
                // Truco de pro: Damos permisos persistentes para que no se pierda al reiniciar
                val flag = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, flag)

                // Guardamos en el ViewModel
                viewModel.actualizarFotoPerfil(uri.toString())
            }
        }
    )
    // 👇 VENTANA PARA VER FOTO EN GRANDE
    if (showBigImage && usuario?.fotoPerfil != null) {
        Dialog(onDismissRequest = { showBigImage = false }) {
            Box(modifier = Modifier
                .fillMaxSize()
                .clickable { showBigImage = false }) {
                AsyncImage(
                    model = usuario.fotoPerfil,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background) // DeepBlack
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(24.dp))
        Box(contentAlignment = Alignment.BottomEnd) {
            // 👇 FOTO INTELIGENTE (Si hay foto usa AsyncImage, si no el Icono)
            if (usuario?.fotoPerfil != null) {
                AsyncImage(
                    model = usuario.fotoPerfil,
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .clickable { showMenu = true } // Abre menú
                        .border(2.dp, NeonGreen, androidx.compose.foundation.shape.CircleShape)
                )
            } else {
                Image(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .clickable { showMenu = true } // Abre menú
                        .background(Color.DarkGray)
                        .border(2.dp, NeonGreen, androidx.compose.foundation.shape.CircleShape)
                        .padding(10.dp),
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.LightGray)
                )
            }
            // 👇 EL MENÚ DESPLEGABLE NUEVO
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                modifier = Modifier
                    .background(DeepBlack)
                    .border(1.dp, NeonGreen, RoundedCornerShape(4.dp))
            ) {
                // OPCIÓN 1: VER EN GRANDE (Aquí conectarás tu nueva Screen)
                DropdownMenuItem(
                    text = { Text("Ver en grande 👁️", color = TextWhite) },
                    onClick = {
                        showMenu = false
                        if (usuario?.fotoPerfil != null) {
                            showBigImage = true
                        } else {
                            Toast.makeText(
                                context,
                                "No tienes foto puesta, melón 🍈",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
                // OPCIÓN 2: CAMBIAR FOTO
                DropdownMenuItem(
                    text = { Text("Cambiar foto 📸", color = NeonGreen) },
                    onClick = {
                        showMenu = false
                        // Lanzamos el selector para que busque solo imagenes
                        launcher.launch(
                            androidx.activity.result.PickVisualMediaRequest(
                                androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    }
                )
                // OPCIÓN 3: ELIMINAR (Destructiva)
                DropdownMenuItem(
                    text = { Text("Eliminar foto 🗑️", color = Color(0xFFFF4D4D)) },
                    onClick = {
                        showMenu = false
                        viewModel.actualizarFotoPerfil(null) // Ponemos null en la BBDD
                        Toast.makeText(context, "Foto borrada", Toast.LENGTH_SHORT).show()
                    }
                )
            }
            //bolita para mostrar nivel
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(NeonGreen, androidx.compose.foundation.shape.CircleShape)
                    .border(
                        2.dp,
                        DeepBlack,
                        androidx.compose.foundation.shape.CircleShape
                    ), // Borde negro para separar
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${nivelCalculado.toInt()}",
                    color = DeepBlack,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        // Textos de Nombre
        Text(
            text = "@${usuario?.username ?: "Gamer"}",
            style = MaterialTheme.typography.titleLarge,
            color = TextWhite,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = usuario?.name ?: "Desconocido",
            style = MaterialTheme.typography.bodyMedium,
            color = NeonGreen
        )

        Spacer(modifier = Modifier.height(24.dp))

        //Estadisticas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tarjeta 1 juegos
            CartaEstadistica(
                modifier = Modifier.weight(1f),
                number = "$juegosCompletados",
                label = "Juegos Completados",
                color = StatusYellow // Amarillo
            )
            // Tarjeta 2 horas
            CartaEstadistica(
                modifier = Modifier.weight(1f),
                number = "${horasBonitas}h",
                label = "Tiempo Total",
                color = NeonGreen // Verde
            )
        }

        Spacer(modifier = Modifier.height(32.dp))


        //columna de ajustes
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "AJUSTES",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )

            // Opciones del menú
            OpcionDePerfilItem(Icons.Default.Settings, "Configuración de Cuenta")
            OpcionDePerfilItem(Icons.Default.Notifications, "Notificaciones")
            OpcionDePerfilItem(Icons.Default.Security, "Privacidad")

            // Botón de Salir (Rojo)
            OpcionDePerfilItem(
                icon = Icons.Default.ExitToApp,
                text = "Cerrar Sesión",
                isDestructive = true,
                onClick = {
                    // 1. Borramos los datos del usuario en memoria
                    viewModel.currentUserId = -1
                    viewModel.usuarioActivo = null
                    // 2. Navegamos al Login y BORRAMOS el historial para no poder volver atrás
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true } // ¡Borrón y cuenta nueva!
                    }
                }
            )
        }

    }
}

@Composable
fun CartaEstadistica(
    modifier: Modifier = Modifier,
    number: String,
    label: String,
    color: Color
) {
    Card(

        modifier = modifier.height(80.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.headlineSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun OpcionDePerfilItem(
    icon: ImageVector,
    text: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit = {}
) {
    val colorContenido = if (isDestructive) Color(0xFFFF4D4D) else TextWhite
    val colorIcono = if (isDestructive) Color(0xFFFF4D4D) else NeonGreen

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono Izquierda
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colorIcono,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Texto
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor,
                modifier = Modifier.weight(1f) // Empuja la flecha a la derecha
            )

            // Flechita Derecha (Solo si no es Log Out)
            if (!isDestructive) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }

        }
    }
}


//@Preview(showBackground = true)
//@Composable
//fun MainScreenPreview() {
//    PlayZyTheme { MainScreen() }
//}

//
//@Preview(showBackground = true)
//@Composable
//fun HallOfFamePreview() {
//    PlayZyTheme { HallOfFameScreen() }
//}
//
//@Preview(showBackground = true)
//@Composable
//fun PlayZone() {
//    PlayZyTheme { PlayZoneScreen() }
//}

//    @Preview(showBackground = true)
//    @Composable
//    fun PlayZone() {
//        PlayZyTheme { ProfileScreen() }
//    }