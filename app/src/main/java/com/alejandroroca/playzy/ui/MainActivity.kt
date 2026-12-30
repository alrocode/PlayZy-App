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
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.alejandroroca.playzy.ui.theme.MontserratFont
import com.alejandroroca.playzy.ui.theme.NeonPurple
import com.alejandroroca.playzy.ui.theme.OrbitronFont
import com.alejandroroca.playzy.ui.theme.VividPurple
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

                    composable("configuracion") {
                        ConfiguracionScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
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
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = if (modoVista == "Detallado") Icons.Default.ViewList else Icons.Default.GridView,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = modoVista,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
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
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        Icons.Default.Sort,
                        contentDescription = null,
                        tint = if (esOrdenPersonalizado) NeonPurple else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (esOrdenPersonalizado) criterioOrden else "Orden: Recientes",
                        color = if (esOrdenPersonalizado) NeonPurple else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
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
    val nivelActual = nivelCalculado.toInt()
    val progresoNivel = (nivelCalculado - nivelActual).coerceIn(0f, 1f)
    val codigoJugador = "P-${String.format("%02d", usuario?.id ?: 0)}"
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { showBigImage = false }
            ) {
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

    val dividerColor = Color.White.copy(alpha = 0.12f)
    val cardShape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = 18.dp,
        bottomEnd = 36.dp
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background) // DeepBlack
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Cabecera igual que en Biblioteca de Juegos y Hall of Fame
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Perfil",
                style = MaterialTheme.typography.headlineMedium,
                color = TextWhite,
                fontWeight = FontWeight.Bold
            )
        }

        // Tarjeta de identificación de usuario
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            NeonPurple,
                            Color(0xFFA06AF7)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                // Cabecera de la tarjeta
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "IDENTIFICACIÓN",
                        fontFamily = MontserratFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp,
                        color = DeepBlack.copy(alpha = 0.78f)
                    )
                    Text(
                        text = codigoJugador,
                        fontFamily = OrbitronFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        color = DeepBlack.copy(alpha = 0.78f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(
                    thickness = 1.dp,
                    color = DeepBlack.copy(alpha = 0.22f)
                )
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "Nivel ",
                                fontFamily = MontserratFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = DeepBlack.copy(alpha = 0.82f),
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                            Text(
                                text = "$nivelActual",
                                fontFamily = OrbitronFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = DeepBlack
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "@${usuario?.username ?: "Gamer"}",
                            fontFamily = OrbitronFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 23.sp,
                            color = DeepBlack,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = usuario?.name ?: "Desconocido",
                            fontFamily = MontserratFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = DeepBlack.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Barra de progreso real hacia el siguiente nivel
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(DeepBlack.copy(alpha = 0.16f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progresoNivel)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(DeepBlack)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "${(progresoNivel * 100).toInt()}% para nivel ${nivelActual + 1}",
                            fontFamily = MontserratFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            color = DeepBlack.copy(alpha = 0.72f)
                        )
                    }

                    // Visor recto con foto de perfil (o cuadrado/cruz si no hay foto)
                    Box(
                        modifier = Modifier
                            .size(94.dp)
                            .clickable { showMenu = true },
                        contentAlignment = Alignment.Center
                    ) {
                        // Esquinas rectas del visor
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val bracketColor = VividPurple.copy(alpha = 0.45f)
                            val strokeW = 2.dp.toPx()
                            val len = size.minDimension * 0.22f
                            val pad = strokeW / 2f

                            drawLine(bracketColor, Offset(pad, pad), Offset(pad + len, pad), strokeW, StrokeCap.Square)
                            drawLine(bracketColor, Offset(pad, pad), Offset(pad, pad + len), strokeW, StrokeCap.Square)
                            drawLine(bracketColor, Offset(size.width - pad, pad), Offset(size.width - pad - len, pad), strokeW, StrokeCap.Square)
                            drawLine(bracketColor, Offset(size.width - pad, pad), Offset(size.width - pad, pad + len), strokeW, StrokeCap.Square)
                            drawLine(bracketColor, Offset(pad, size.height - pad), Offset(pad + len, size.height - pad), strokeW, StrokeCap.Square)
                            drawLine(bracketColor, Offset(pad, size.height - pad), Offset(pad, size.height - pad - len), strokeW, StrokeCap.Square)
                            drawLine(bracketColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - len, size.height - pad), strokeW, StrokeCap.Square)
                            drawLine(bracketColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - len), strokeW, StrokeCap.Square)
                        }

                        if (usuario?.fotoPerfil != null) {
                            AsyncImage(
                                model = usuario.fotoPerfil,
                                contentDescription = "Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.5.dp, DeepBlack.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                            )
                        } else {
                            // Cruz recta cuando no hay foto
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp)
                            ) {
                                val crossColor = VividPurple.copy(alpha = 0.36f)
                                val borderColor = VividPurple.copy(alpha = 0.55f)
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val arm = size.minDimension * 0.42f
                                val thick = arm * 0.62f

                                drawLine(crossColor, Offset(cx - arm, cy), Offset(cx + arm, cy), thick, StrokeCap.Butt)
                                drawLine(crossColor, Offset(cx, cy - arm), Offset(cx, cy + arm), thick, StrokeCap.Butt)
                                drawCircle(
                                    color = NeonPurple.copy(alpha = 0.85f),
                                    radius = thick * 0.24f,
                                    center = Offset(cx, cy)
                                )
                                drawRect(
                                    color = borderColor,
                                    topLeft = Offset(cx - arm, cy - thick / 2f),
                                    size = androidx.compose.ui.geometry.Size(arm * 2f, thick),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                                )
                                drawRect(
                                    color = borderColor,
                                    topLeft = Offset(cx - thick / 2f, cy - arm),
                                    size = androidx.compose.ui.geometry.Size(thick, arm * 2f),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                                )
                            }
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
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Estadísticas con separadores finos
        HorizontalDivider(thickness = 1.dp, color = dividerColor)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CartaEstadistica(
                modifier = Modifier.weight(1f),
                number = "$juegosCompletados",
                label = "Completados",
                color = TextWhite
            )
            VerticalDivider(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(vertical = 10.dp),
                thickness = 1.dp,
                color = dividerColor
            )
            CartaEstadistica(
                modifier = Modifier.weight(1f),
                number = horasBonitas,
                suffix = "h",
                label = "Horas jugadas",
                color = TextWhite
            )
            VerticalDivider(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(vertical = 10.dp),
                thickness = 1.dp,
                color = dividerColor
            )
            CartaEstadistica(
                modifier = Modifier.weight(1f),
                number = "${juegos.size}",
                label = "En colección",
                color = TextWhite
            )
        }
        HorizontalDivider(thickness = 1.dp, color = dividerColor)

        Spacer(modifier = Modifier.height(32.dp))

        // Sección de ajustes
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ajustes",
                    fontFamily = OrbitronFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = TextWhite
                )
                Spacer(modifier = Modifier.width(14.dp))
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    thickness = 1.dp,
                    color = dividerColor
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalDivider(thickness = 1.dp, color = dividerColor)
            OpcionDePerfilItem(
                icon = Icons.Outlined.Settings,
                text = "Configuración de Cuenta",
                onClick = { navController.navigate("configuracion") }
            )
            HorizontalDivider(thickness = 1.dp, color = dividerColor)
            OpcionDePerfilItem(
                icon = Icons.AutoMirrored.Outlined.ExitToApp,
                text = "Cerrar sesión",
                isDestructive = true,
                onClick = {
                    showConfirmarCerrarSesion = true
                }
            )
            HorizontalDivider(thickness = 1.dp, color = dividerColor)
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
    color: Color = TextWhite,
    suffix: String = ""
) {
    Column(
        modifier = modifier.padding(vertical = 16.dp, horizontal = 4.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        fontFamily = OrbitronFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = color
                    )
                ) {
                    append(number)
                }
                if (suffix.isNotEmpty()) {
                    withStyle(
                        SpanStyle(
                            fontFamily = MontserratFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = color.copy(alpha = 0.65f)
                        )
                    ) {
                        append(" $suffix")
                    }
                }
            },
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontFamily = MontserratFont,
            fontWeight = FontWeight.Normal,
            fontSize = 11.sp,
            color = TextWhite.copy(alpha = 0.6f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun OpcionDePerfilItem(
    icon: ImageVector,
    text: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit = {}
) {
    val coralRed = Color(0xFFE07A7A)
    val colorContenido = if (isDestructive) coralRed else TextWhite.copy(alpha = 0.90f)
    val colorIcono = if (isDestructive) coralRed.copy(alpha = 0.90f) else TextWhite.copy(alpha = 0.55f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // icono izquierda
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colorIcono,
            modifier = Modifier.size(21.dp)
        )

        Spacer(modifier = Modifier.width(14.dp))

        // Texto
        Text(
            text = text,
            fontFamily = MontserratFont,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = colorContenido,
            modifier = Modifier.weight(1f)
        )

        // Flechita Derecha
        if (!isDestructive) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextWhite.copy(alpha = 0.45f),
                modifier = Modifier.size(20.dp)
            )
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