package com.example.pokedex.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.pokedex.R
import com.example.pokedex.viewmodel.PokemonViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(pokemonId: Int, pokemonViewModel: PokemonViewModel, navController: NavController) {
    val pokemon = pokemonViewModel.allPokemon.collectAsState().value.find { it.id == pokemonId }

    if (pokemon == null) {
        Text("Pokémon not found", modifier = Modifier.padding(16.dp))
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = pokemon.name) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            if (!pokemon.imageUri.isNullOrEmpty()) {
                AsyncImage(
                    model = pokemon.imageUri,
                    contentDescription = "Pokemon Image",
                    modifier = Modifier
                        .size(160.dp)
                        .padding(8.dp)
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.ic_pokemontitle),
                    contentDescription = "Default Pokemon Image",
                    modifier = Modifier.size(160.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2C))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DetailRow("Region", pokemon.region)
                    DetailRow("Type", pokemon.type)
                    DetailRow("Gender", pokemon.gender)
                    DetailRow("Level", pokemon.level.toString())
                    DetailRow("Legendary", if (pokemon.isLegendary) "Yes" else "No")
                    if (!pokemon.notes.isNullOrEmpty()) {
                        DetailRow("Notes", pokemon.notes)
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.LightGray)
        Text(text = value, fontSize = 16.sp, color = Color.White)
    }
}
