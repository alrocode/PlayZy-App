package com.alejandroroca.playzy.ui


import android.os.Bundle
import androidx.activity.*
import androidx.activity.compose.*
import com.alejandroroca.playzy.ui.screens.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
                0 -> GameListScreen()
                1 -> GameListScreen()
                2 -> ProfileScreen()
            }

        }

    }
}

//lista de juegos
data class Game(val title: String, val status: String, val color: Color)

@Composable
fun GameListScreen() {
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
            Button(
                onClick = {/*programacion del filtro*/ },
                modifier = Modifier.weight(1f), //mitad espacio
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    Icons.Default.GridView,
                    contentDescription = null,
                    tint = TextWhite,
                    modifier = Modifier.size(18.dp)
                )
                Spacer()
            }
        }
    }
}

@Composable
fun FavoritesScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2D004D)),
        contentAlignment = Alignment.Center
    ) {

        Text("Favoritos", style = MaterialTheme.typography.displayLarge, color = Color.White)
    }
}

@Composable
fun ProfileScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000)),
        contentAlignment = Alignment.Center
    ) {
        Text("Perfil de Usuario", style = MaterialTheme.typography.displayLarge)
    }
}

@Preview(showBackground = true)
@Composable
fun GameListPreview() {
    PlayZyTheme { GameListScreen() }
}

@Preview(showBackground = true)
@Composable
fun FavoritesPreview() {
    PlayZyTheme { FavoritesScreen() }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    PlayZyTheme { MainScreen() }
}