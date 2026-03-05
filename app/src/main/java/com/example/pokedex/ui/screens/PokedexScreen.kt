package com.example.pokedex.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.pokedex.DropdownMenuBox
import com.example.pokedex.data.Pokemon
import com.example.pokedex.viewmodel.PokemonViewModel

@Composable
fun PokedexScreen(pokemonViewModel: PokemonViewModel, navController: NavController) {
    val pokemonList by pokemonViewModel.filteredPokemon.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var selectedGender by remember { mutableStateOf<String?>(null) }
    var showLegendaryOnly by remember { mutableStateOf(false) }
    var favoritesOnly by remember { mutableStateOf(false) }


    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                pokemonViewModel.setSearchQuery(it)
            },
            label = { Text("Search Pokémon") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            DropdownMenuBox(
                selected = selectedType ?: "Type",
                options = listOf("Electric", "Fire", "Water", "Grass", "Psychic", "Other", "All"),
                onOptionSelected = { selected ->
                    selectedType = if (selected == "All") null else selected
                    pokemonViewModel.setFilter(selectedType, selectedGender, showLegendaryOnly)
                }
            )
            DropdownMenuBox(
                selected = selectedGender ?: "Gender",
                options = listOf("Male", "Female", "Unknown", "All"),
                onOptionSelected = { selected ->
                    selectedGender = if (selected == "All") null else selected
                    pokemonViewModel.setFilter(selectedType, selectedGender, showLegendaryOnly)
                }
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = showLegendaryOnly,
                    onCheckedChange = {
                        showLegendaryOnly = it
                        pokemonViewModel.setFilter(selectedType, selectedGender, showLegendaryOnly)
                    }
                )
                Text("Legendary")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(pokemonList) { pokemon ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            navController.navigate("detail/${pokemon.id}")
                        },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2C))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(modifier = Modifier.weight(1f)) {
                            if (!pokemon.imageUri.isNullOrEmpty()) {
                                AsyncImage(
                                    model = pokemon.imageUri,
                                    contentDescription = pokemon.name,
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(pokemon.name, style = MaterialTheme.typography.titleMedium)
                                Text("${pokemon.type} Type")
                            }
                        }
                        Row {
                            IconButton(onClick = {
                                pokemonViewModel.setSelectedPokemon(pokemon)
                                navController.navigate("add_edit")
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                            }
                            IconButton(onClick = {
                                pokemonViewModel.deletePokemon(pokemon)
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                            IconButton(onClick = {
                                val updated = pokemon.copy(isFavorite = !pokemon.isFavorite)
                                pokemonViewModel.updatePokemon(updated)
                            }) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = "Favorite",
                                    tint = if (pokemon.isFavorite) Color.Yellow else Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
