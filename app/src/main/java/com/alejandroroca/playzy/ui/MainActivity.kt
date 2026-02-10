package com.alejandroroca.playzy.ui

import android.R
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.alejandroroca.playzy.ui.theme.PlayZyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlayZyTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { 3 })

    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize()
    ) { page ->
        when (page) {
            0 -> GameListScreen()
            1 -> FavoritesScreen()
            2 -> ProfileScreen()
        }

    }

}

@Composable
fun GameListScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1A1A)),
        contentAlignment = Alignment.Center
    ) {
        Text("Lista de Juegos", style = MaterialTheme.typography.displayLarge, color = Color.White)
    }
}

@Composable
fun FavoritesScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2D004D)),
        contentAlignment = Alignment.Center
    ){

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