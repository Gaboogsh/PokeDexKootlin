package com.example.pokedex.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.pokedex.R
import com.example.pokedex.data.Pokemon

@Composable
fun HomeScreen(userId: String?, pokemonViewModel: com.example.pokedex.viewmodel.PokemonViewModel, navController: NavController) {
    val allPokemon by pokemonViewModel.allPokemon.collectAsState()
    val recent = allPokemon.takeLast(3).reversed()
    val favorites = allPokemon.filter { it.isFavorite }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Welcome, ${userId ?: "Trainer"}!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Recent Entries",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )

        if (recent.isEmpty()) {
            Text("No entries yet.", modifier = Modifier.padding(8.dp))
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(recent) { pokemon ->
                    PokemonCardHome(pokemon, navController)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Favorites",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )

        if (favorites.isEmpty()) {
            Text("No favorite Pokémon yet.", modifier = Modifier.padding(8.dp))
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(favorites) { pokemon ->
                    PokemonCardHome(pokemon, navController)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text("Quick Access", fontSize = 16.sp, fontWeight = FontWeight.Medium)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = { navController.navigate("add_edit") }) {
                Text("Add Entry")
            }
            Button(onClick = {
                val randomPokemon = pokemonViewModel.getRandomPokemon()
                randomPokemon?.let {
                    navController.navigate("detail/${it.id}")
                }
            }) {
                Text("Surprise Me")
            }
        }
    }
}

@Composable
fun PokemonCardHome(pokemon: Pokemon, navController: NavController) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        modifier = Modifier
            .width(160.dp)
            .clickable {
                navController.navigate("detail/${pokemon.id}")
            }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(12.dp)
        ) {
            if (!pokemon.imageUri.isNullOrEmpty()) {
                AsyncImage(
                    model = pokemon.imageUri,
                    contentDescription = pokemon.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(96.dp)
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.ic_pokemontitle),
                    contentDescription = "Default Pokemon",
                    modifier = Modifier.size(96.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(pokemon.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(pokemon.type, fontSize = 14.sp)
        }
    }
}
