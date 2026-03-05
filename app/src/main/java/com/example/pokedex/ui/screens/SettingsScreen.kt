package com.example.pokedex

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.pokedex.viewmodel.PokemonViewModel
import com.example.pokedex.viewmodel.LoginViewModel

@Composable
fun SettingsScreen(
    navController: NavController,
    pokemonViewModel: PokemonViewModel,
    loginViewModel: LoginViewModel,
    userId: String?
) {
    var themeMode by remember { mutableStateOf("System") }
    var soundEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text("Settings", fontSize = 26.sp, fontWeight = FontWeight.Bold)

        Divider()

        Text("Theme Mode", fontWeight = FontWeight.Medium)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("Light", "Dark", "System").forEach { mode ->
                FilterChip(
                    selected = themeMode == mode,
                    onClick = { themeMode = mode },
                    label = { Text(mode) }
                )
            }
        }

        Divider()

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Enable Sound FX")
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = soundEnabled,
                onCheckedChange = { soundEnabled = it }
            )
        }

        Divider()

        Text("About the App", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text("Version: 1.0")
        Text("Made by: Belson Gabriel D. Tan")
        Text("Built using Jetpack Compose")

        Spacer(modifier = Modifier.height(16.dp))

         Text("Credits & Acknowledgements", fontWeight = FontWeight.Medium)
        Text("- Icons: Material Icons")
        Text("- Libraries: Jetpack Compose, Navigation Compose, Room, Coil, Lifecycle ViewModel, Activity Result API")

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                loginViewModel.logout()
                navController.navigate("home") {
                    popUpTo("home") { inclusive = true }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text("Logout", color = MaterialTheme.colorScheme.onError)
        }
    }
}

