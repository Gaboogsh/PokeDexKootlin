package com.example.pokedex.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import com.example.pokedex.AppNavigation
import com.example.pokedex.viewmodel.LoginViewModel
import com.example.pokedex.viewmodel.PokemonViewModel
import com.example.pokedex.R
import androidx.compose.material3.CenterAlignedTopAppBar

enum class BottomNavItem(val label: String, val icon: Int, val route: String) {
    HOME("Home", R.drawable.ic_home, "home"),
    POKEDEX("Pokédex", R.drawable.ic_pokedex, "pokedex"),
    SETTINGS("Settings", R.drawable.ic_settings, "settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    loginViewModel: LoginViewModel,
    pokemonViewModel: PokemonViewModel,
) {
    val navController = rememberNavController()
    var selectedTab by remember { mutableStateOf(BottomNavItem.HOME) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Image(
                        painter = painterResource(id = R.drawable.ic_pokemontitle),
                        contentDescription = "Pokédex Title",
                        modifier = Modifier.size(120.dp)
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                BottomNavItem.values().forEach { item ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                painter = painterResource(id = item.icon),
                                contentDescription = item.label,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = { Text(item.label) },
                        selected = selectedTab == item,
                        onClick = {
                            selectedTab = item
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(modifier = Modifier.padding(innerPadding)) {
            AppNavigation(
                navController = navController,
                loginViewModel = loginViewModel,
                pokemonViewModel = pokemonViewModel,
            )
        }
    }
}
