@file:OptIn(ExperimentalFoundationApi::class)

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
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
import com.alejandroroca.playzy.ui.theme.NeonPurple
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

                NavHost(navController = navController, startDestination = "splash") {
                    composable("splash") {
                        SplashScreen(
                            onFinished = {
                                viewModel.comprobarSesionActiva(
                                    onSesionValida = { userId ->
                                        viewModel.currentUserId = userId
                                        navController.navigate("home") {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    },
                                    onSinSesion = {
                                        navController.navigate("login") {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    }
                                )
                            }
                        )
                    }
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

                                navController.navigate("registro")
                            }
                        )
                    }
                    composable("registro") {
                        RegistroScreen(
                            viewModel = viewModel,
                            onNavigateToLogin = {
                                //vuelve al login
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


                    composable(
                        "detalle_juego/{juegoId}",
                        arguments = listOf(navArgument("juegoId") { type = NavType.IntType })
                    ) { backStackEntry ->

                        val juegoId = backStackEntry.arguments?.getInt("juegoId") ?: 0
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
                            selectedTextColor = NeonPurple,
                            indicatorColor = NeonPurple,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        },
        //boton del mas flotante de añadir juego
        floatingActionButton = {
            if (pagerState.currentPage == 1) {
                FloatingActionButton(
                    onClick = { navController.navigate("add_game") },
                    containerColor = NeonPurple,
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
                1 -> BibliotecaJuegosScreen(navController, viewModel)
                2 -> ZonaJuegoScreen(viewModel)
                3 -> PerfilScreen(viewModel, navController)
            }

        }

    }
}


data class JuegoVisual(
    val id: Int,
    val title: String,
    val status: String,
    val color: Color,
    val imageUrl: String?
)

//Pantalla Home
@Composable
fun BibliotecaJuegosScreen(navController: NavController, viewModel: JuegoViewModel) {
    //lista de juegos
    val juegosList by viewModel.juegosActivos.collectAsState()
    var showRatingDialog by remember { mutableStateOf(false) }
    var selectedGameId by remember { mutableStateOf<Int?>(null) }
    var nota by remember { mutableFloatStateOf(5f) }
    var busqueda by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    // Estados de vista y ordenación
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("playzy_prefs", android.content.Context.MODE_PRIVATE)
    }
    val userKey = viewModel.currentUserId.toString()
    val claveModoUsuario = "modo_vista_$userKey"
    val claveTamanioUsuario = "tamanio_vista_$userKey"

    var modoVista by remember { mutableStateOf("Básico") }
    var tamanioVista by remember { mutableStateOf("Grande") }

    LaunchedEffect(viewModel.currentUserId) {
        modoVista = prefs.getString(claveModoUsuario, "Básico") ?: "Básico"
        tamanioVista = prefs.getString(claveTamanioUsuario, "Grande") ?: "Grande"
    }



    var criterioOrden by remember { mutableStateOf("Recientes") }

    var showModoMenu by remember { mutableStateOf(false) }
    var showTamanioMenu by remember { mutableStateOf(false) }
    var showOrdenMenu by remember { mutableStateOf(false) }


    val opcionesOrden = listOf("Recientes", "A - Z", "Z - A", "Más jugados", "Estado")

    val estaBuscando = busqueda.isNotBlank()
    val juegosFiltrados = juegosList
        .filter { juego ->
            juego.titulo.contains(busqueda.trim(), ignoreCase = true)
        }
        .let { lista ->
            when (criterioOrden) {
                "A - Z" -> lista.sortedBy { it.titulo.lowercase() }
                "Z - A" -> lista.sortedByDescending { it.titulo.lowercase() }
                "Más jugados" -> lista.sortedByDescending { it.horasJugadas }
                "Estado" -> lista.sortedBy { it.estado }
                else -> lista.sortedByDescending { it.id } // "Recientes"
            }
        }

    val columnasGrid = when (tamanioVista) {
        "Mediano" -> 3
        "Pequeño" -> 4
        else -> 2
    }

    if (showRatingDialog && selectedGameId != null) {
        DialogoPuntuarJuego(
            tituloDialogo = "¡Juego Completado!",
            notaInicial = 5f,
            onDismiss = { showRatingDialog = false },
            onConfirm = { notaElegida ->
                viewModel.completarJuegoConNota(selectedGameId!!, notaElegida)
            }
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }
            .padding(16.dp)
    ) {

        //cabecera
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Biblioteca de Juegos",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )

            Box {
                Surface(
                    onClick = { showTamanioMenu = true },
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInFull,
                            contentDescription = "Tamaño de vista",
                            tint = TextWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = showTamanioMenu,
                    onDismissRequest = { showTamanioMenu = false },
                    modifier = Modifier
                        .background(DeepBlack)
                        .border(1.dp, NeonPurple, RoundedCornerShape(8.dp))
                ) {
                    listOf("Grande", "Mediano", "Pequeño").forEach { tam ->
                        val seleccionado = tamanioVista == tam
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = tam,
                                    color = if (seleccionado) NeonPurple else TextWhite,
                                    fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            trailingIcon = {
                                if (seleccionado) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = NeonPurple,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            onClick = {
                                tamanioVista = tam
                                prefs.edit().putString(claveTamanioUsuario, tam).apply()
                                showTamanioMenu = false
                            }
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        //barra busqueda
        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            singleLine = true,
            placeholder = { Text("Buscar juegos...", color = Color.Gray) },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = if (estaBuscando) NeonPurple else Color.Gray
                )
            },
            trailingIcon = {
                if (busqueda.isNotEmpty()) {
                    IconButton(onClick = { busqueda = "" }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Borrar búsqueda",
                            tint = NeonPurple
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = NeonPurple,
                unfocusedBorderColor = if (estaBuscando) NeonPurple else Color.Transparent
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        //Filtros de vista y ordenación
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // Botón Básico / Detallado
            Box(modifier = Modifier.weight(1f)) {
                Button(
                    onClick = { showModoMenu = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = if (modoVista == "Detallado") Icons.Default.ViewList else Icons.Default.GridView,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = modoVista,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }

                DropdownMenu(
                    expanded = showModoMenu,
                    onDismissRequest = { showModoMenu = false },
                    modifier = Modifier
                        .background(DeepBlack)
                        .border(1.dp, NeonPurple, RoundedCornerShape(8.dp))
                ) {
                    listOf("Básico", "Detallado").forEach { modo ->
                        val seleccionado = modoVista == modo
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = modo,
                                    color = if (seleccionado) NeonPurple else TextWhite,
                                    fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            trailingIcon = {
                                if (seleccionado) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = NeonPurple,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            onClick = {
                                modoVista = modo
                                prefs.edit().putString(claveModoUsuario, modo).apply()
                                showModoMenu = false
                            }
                        )
                    }
                }
            }


            // Botón Ordenar
            Box(modifier = Modifier.weight(1f)) {
                val esOrdenPersonalizado = criterioOrden != "Recientes"
                Button(
                    onClick = { showOrdenMenu = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        Icons.Default.Sort,
                        contentDescription = null,
                        tint = if (esOrdenPersonalizado) NeonPurple else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (esOrdenPersonalizado) criterioOrden else "Orden: Recientes",
                        color = if (esOrdenPersonalizado) NeonPurple else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }

                DropdownMenu(
                    expanded = showOrdenMenu,
                    onDismissRequest = { showOrdenMenu = false },
                    modifier = Modifier
                        .background(DeepBlack)
                        .border(1.dp, NeonPurple, RoundedCornerShape(8.dp))
                ) {
                    opcionesOrden.forEach { criterio ->
                        val seleccionado = criterioOrden == criterio
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = criterio,
                                    color = if (seleccionado) NeonPurple else TextWhite,
                                    fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            trailingIcon = {
                                if (seleccionado) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = NeonPurple,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            onClick = {
                                criterioOrden = criterio
                                showOrdenMenu = false
                            }
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        // PArte de los juegos
        if (estaBuscando && juegosFiltrados.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No hay resultados para \"${busqueda.trim()}\"",
                        color = Color.Gray
                    )
                }
            }
        } else if (modoVista == "Detallado") {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(juegosFiltrados, key = { it.id }) { juegoBBDD ->
                    CartaJuegoDetallada(
                        juego = juegoBBDD,
                        tamanio = tamanioVista,
                        onClick = {
                            navController.navigate("detalle_juego/${juegoBBDD.id}")
                        },
                        onLongClick = {
                            selectedGameId = juegoBBDD.id
                            nota = 5f
                            showRatingDialog = true
                        }
                    )
                }
            }
        } else {
            val altoCarta = when (tamanioVista) {
                "Mediano" -> 165.dp
                "Pequeño" -> 130.dp
                else -> 220.dp
            }
            val esCompacto = tamanioVista == "Pequeño"

            LazyVerticalGrid(
                columns = GridCells.Fixed(columnasGrid),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(juegosFiltrados, key = { it.id }) { juegoBBDD ->
                    val estadoEtiqueta = if (esCompacto) {
                        juegoBBDD.estado.firstOrNull()?.uppercase() ?: ""
                    } else {
                        juegoBBDD.estado
                    }

                    val juegoVisual = JuegoVisual(
                        id = juegoBBDD.id,
                        title = juegoBBDD.titulo,
                        status = estadoEtiqueta,
                        imageUrl = juegoBBDD.imageUrl,
                        color = when (juegoBBDD.estado) {
                            "Playing" -> NeonGreen
                            "Completed" -> StatusYellow
                            else -> StatusGray
                        }
                    )

                    CartaJuegoHome(
                        game = juegoVisual,
                        altoTarjeta = altoCarta,
                        compacto = esCompacto,
                        onClick = {
                            navController.navigate("detalle_juego/${juegoBBDD.id}")
                        },
                        onLongClick = {
                            selectedGameId = juegoBBDD.id
                            nota = 5f
                            showRatingDialog = true
                        }
                    )
                }
            }
        }
    }
}
//cada juego

@Composable
fun CartaJuegoHome(
    game: JuegoVisual,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    altoTarjeta: androidx.compose.ui.unit.Dp = 220.dp,
    compacto: Boolean = false
) {
    var showMenu by remember { mutableStateOf(false) }

    val haptics = LocalHapticFeedback.current
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .height(altoTarjeta)
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onClick() },
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    showMenu = true
                }
            ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (game.imageUrl != null) {
                AsyncImage(
                    model = game.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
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
                            .size(if (compacto) 36.dp else 64.dp),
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
                    text = game.status,
                    modifier = Modifier.padding(
                        horizontal = if (compacto) 6.dp else 8.dp,
                        vertical = if (compacto) 2.dp else 4.dp
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = DeepBlack,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, DeepBlack)
                        )
                    )
                    .padding(if (compacto) 8.dp else 12.dp)
            ) {
                Text(
                    text = game.title,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compacto) 11.sp else 14.sp,
                    maxLines = 1
                )
            }

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                modifier = Modifier
                    .background(DeepBlack)
                    .border(1.dp, NeonPurple, RoundedCornerShape(4.dp))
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
                        onLongClick()
                        showMenu = false
                    }
                )
            }
        }
    }
}
@Composable
fun CartaJuegoDetallada(
    juego: Juego,
    tamanio: String = "Grande",
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val colorEstado = when (juego.estado) {
        "Playing" -> NeonGreen
        "Completed" -> StatusYellow
        else -> StatusGray
    }

    val anchoImg = when (tamanio) {
        "Mediano" -> 58.dp
        "Pequeño" -> 46.dp
        else -> 72.dp
    }
    val altoImg = when (tamanio) {
        "Mediano" -> 78.dp
        "Pequeño" -> 62.dp
        else -> 96.dp
    }
    val paddingTarjeta = when (tamanio) {
        "Pequeño" -> 8.dp
        "Mediano" -> 10.dp
        else -> 12.dp
    }
    val estiloTitulo = when (tamanio) {
        "Pequeño" -> MaterialTheme.typography.bodyLarge
        else -> MaterialTheme.typography.titleMedium
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    showMenu = true
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(paddingTarjeta),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (juego.imageUrl != null) {
                AsyncImage(
                    model = juego.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(anchoImg)
                        .height(altoImg)
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .width(anchoImg)
                        .height(altoImg)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.DarkGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Gamepad,
                        contentDescription = null,
                        tint = Color.LightGray,
                        modifier = Modifier.size(if (tamanio == "Pequeño") 20.dp else 24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(if (tamanio == "Pequeño") 10.dp else 12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = juego.titulo,
                    color = TextWhite,
                    style = estiloTitulo,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(if (tamanio == "Pequeño") 2.dp else 4.dp))
                Text(
                    text = "Género: ${juego.genero ?: "Desconocido"}",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = if (tamanio == "Pequeño") 11.sp else 12.sp,
                    maxLines = 1
                )
                Text(
                    text = "Año: ${juego.fechaSalida ?: "Desconocido"} · Jugado: ${juego.horasJugadas.formatearNota()}h",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = if (tamanio == "Pequeño") 11.sp else 12.sp,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(if (tamanio == "Pequeño") 6.dp else 8.dp))
                Surface(
                    color = colorEstado.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, colorEstado)
                ) {
                    Text(
                        text = juego.estado,
                        color = colorEstado,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                modifier = Modifier
                    .background(DeepBlack)
                    .border(1.dp, NeonPurple, RoundedCornerShape(4.dp))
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
                        onLongClick()
                        showMenu = false
                    }
                )
            }
        }
    }
}
@Composable
fun HallOfFameScreen(navController: NavController, viewModel: JuegoViewModel) {

    val juegosCompletadosBBDD by viewModel.juegosCompletados.collectAsState()

    var categoriasSeleccionadas by remember { mutableStateOf<Set<String>>(emptySet()) }
    val juegosPorCategoria = juegosCompletadosBBDD.groupBy { it.categoria ?: "Sin categoría" }
//  en orden
    val todasCategorias =
        listOf("Obra maestra", "Top", "Good", "Mid", "Malo", "Injugable", "Sin categoría")

   //  solo nos quedamos con las categorías que tienen juegos de verdad
    val categoriasConJuegos = todasCategorias.filter { !juegosPorCategoria[it].isNullOrEmpty() }

    val categoriasAMostrar = if (categoriasSeleccionadas.isEmpty()) {
        categoriasConJuegos
    } else {
        categoriasConJuegos.filter { it in categoriasSeleccionadas }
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

        //tarjeta juegos completados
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
                        // Si pulso el de Todos, se vacia la lista de seleccionadas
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

            items(categoriasConJuegos) { categoria ->
                val contador = juegosPorCategoria[categoria]?.size ?: 0
                val estaSeleccionado = categoria in categoriasSeleccionadas

                FilterChip(
                    selected = estaSeleccionado,
                    onClick = {
                        categoriasSeleccionadas = if (estaSeleccionado) {
                            categoriasSeleccionadas - categoria
                        } else {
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
                //  sombrita para que se lea el texto
                Box(modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)))
            } else {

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
            }//nota del juego de arriba a la derecha
            Surface(
                color = StatusYellow,
                shape = RoundedCornerShape(bottomStart = 12.dp),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                val textoNota = if (juego.nota != null) "${juego.nota.formatearNota()}/10" else "Done"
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

//tercera pantalla, de temporizador
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZonaJuegoScreen(viewModel: JuegoViewModel) {
    // estados
    var tiempoSeg by remember { mutableLongStateOf(0L) } // Tiempo en seg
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
                // Calcula el tiempo real
                tiempoSeg = tiempoAcumulado + (System.currentTimeMillis() - inicio) / 1000
            }
        }
    }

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
            text = "Controla tu tiempo",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(48.dp))
        //cronometro visual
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

        //botones random y manual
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

           //boton manual con desplegable
            Box(modifier = Modifier.weight(1f)) {
                OutlinedButton(
                    onClick = { showMenu = !showMenu },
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

               //desplegable
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier
                        .background(DeepBlack)
                        .border(1.dp, NeonPurple, RoundedCornerShape(4.dp))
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
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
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
fun PerfilScreen(
    viewModel: JuegoViewModel,
    navController: NavController
) {

    val usuario = viewModel.usuarioActivo
    val juegos by viewModel.juegosDelUsuario.collectAsState()
    val context = LocalContext.current
    //estado del menu de foto
    var showMenu by remember { mutableStateOf(false) }
    var showBigImage by remember { mutableStateOf(false) }

    // estadisticas reales
    val juegosCompletados = juegos.count { it.estado == "Completed" }
    val horasTotales = juegos.sumOf { it.horasJugadas.toDouble() }.toFloat()
    val horasBonitas = String.format("%.1f", horasTotales)

    // sistema nivel
    val nivelCalculado = juegos.size + (horasTotales / 5)
    //variable para confirmar si esta seguro de cerrar sesion
    var showConfirmarCerrarSesion by remember { mutableStateOf(false) }
    // lanzador de la galeria de google
    val launcher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            // cuando el usuario elige foto da una URI
            if (uri != null) {
                // permisos persistentes para que no se pierda al reiniciar
                val flag = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, flag)

                // Guardamos en el ViewModel
                viewModel.actualizarFotoPerfil(uri.toString())
            }
        }
    )
    // ventana de ver la foto en grande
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
            //si hay foto usa la foto sino un icono predeterminado
            if (usuario?.fotoPerfil != null) {
                AsyncImage(
                    model = usuario.fotoPerfil,
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .clickable { showMenu = true } // Abre menú
                        .border(2.dp, NeonPurple, androidx.compose.foundation.shape.CircleShape)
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
                        .border(2.dp, NeonPurple, androidx.compose.foundation.shape.CircleShape)
                        .padding(10.dp),
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.LightGray)
                )
            }
            //menu desplegable foto
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                modifier = Modifier
                    .background(DeepBlack)
                    .border(1.dp, NeonPurple, RoundedCornerShape(4.dp))
            ) {
                // ver en grande
                DropdownMenuItem(
                    text = { Text("Ver en grande 👁️", color = TextWhite) },
                    onClick = {
                        showMenu = false
                        if (usuario?.fotoPerfil != null) {
                            showBigImage = true
                        } else {
                            Toast.makeText(
                                context,
                                "No tienes foto puesta",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
                // cambiar foto
                DropdownMenuItem(
                    text = { Text("Cambiar foto 📸", color = NeonPurple) },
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
                // eliminar foto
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
                    .background(NeonPurple, androidx.compose.foundation.shape.CircleShape)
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
            color = NeonPurple
        )

        Spacer(modifier = Modifier.height(24.dp))

        //Estadisticas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // juegos completados
            CartaEstadistica(
                modifier = Modifier.weight(1f),
                number = "$juegosCompletados",
                label = "Juegos Completados",
                color = StatusYellow // Amarillo
            )
            // tiempo total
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

            // opciones del menu
            OpcionDePerfilItem(Icons.Default.Settings, "Configuración de Cuenta")
            OpcionDePerfilItem(Icons.Default.Notifications, "Notificaciones")
            OpcionDePerfilItem(Icons.Default.Security, "Privacidad")

            // btn salir
            OpcionDePerfilItem(
                icon = Icons.Default.ExitToApp,
                text = "Cerrar Sesión",
                isDestructive = true,
                onClick = {
                    showConfirmarCerrarSesion = true
                }
            )
        }

    }
    if (showConfirmarCerrarSesion) {
        AlertDialog(
            onDismissRequest = { showConfirmarCerrarSesion = false },
            title = { Text("Cerrar sesión") },
            text = {
                Text("¿Seguro que quieres cerrar sesión en PlayZy?")
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF4D4D),
                        contentColor = TextWhite
                    ),
                    onClick = {
                        showConfirmarCerrarSesion = false
                        viewModel.cerrarSesion()
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                ) {
                    Text("Cerrar sesión")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showConfirmarCerrarSesion = false }
                ) {
                    Text("Cancelar")
                }
            }
        )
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
    val colorIcono = if (isDestructive) Color(0xFFFF4D4D) else NeonPurple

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
            // icono izquierda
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

            // Flechita Derecha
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