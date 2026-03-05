package com.example.pokedex

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import coil.compose.AsyncImage
import com.example.pokedex.data.Pokemon
import com.example.pokedex.viewmodel.PokemonViewModel
import kotlinx.coroutines.launch

@Composable
fun CreateEditPokemonScreen(
    pokemonViewModel: PokemonViewModel,
    existingPokemon: Pokemon? = null,
    onDone: () -> Unit = {}
) {
    val name = remember { mutableStateOf(existingPokemon?.name ?: "") }
    val level = remember { mutableStateOf(existingPokemon?.level?.toString() ?: "") }
    val gender = remember { mutableStateOf(existingPokemon?.gender ?: "Male") }
    val type = remember { mutableStateOf(existingPokemon?.type ?: "Electric") }
    val isLegendary = remember { mutableStateOf(existingPokemon?.isLegendary ?: false) }
    val notes = remember { mutableStateOf(existingPokemon?.notes ?: "") }
    val selectedImageUri = remember { mutableStateOf(existingPokemon?.imageUri) }
    val regions = listOf("Kanto", "Johto", "Hoenn")
    var selectedRegion by remember { mutableStateOf(existingPokemon?.region ?: regions[0]) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var levelError by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri.value = uri?.toString()
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Create/Edit Pokémon", style = MaterialTheme.typography.headlineSmall)

            OutlinedTextField(
                value = name.value,
                onValueChange = {
                    name.value = it
                    nameError = null
                },
                label = { Text("Name") },
                isError = nameError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (nameError != null) Text(nameError!!, color = Color.Red)

            Text("Region", style = MaterialTheme.typography.labelLarge)
            regions.forEach { region ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedRegion == region,
                        onClick = { selectedRegion = region }
                    )
                    Text(region)
                }
            }

            OutlinedTextField(
                value = level.value,
                onValueChange = {
                    level.value = it
                    levelError = null
                },
                label = { Text("Level") },
                isError = levelError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (levelError != null) Text(levelError!!, color = Color.Red)

            OutlinedTextField(
                value = notes.value,
                onValueChange = { notes.value = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Row {
                Text("Gender: ")
                Spacer(modifier = Modifier.width(8.dp))
                DropdownMenuBox(
                    selected = gender.value,
                    options = listOf("Male", "Female", "Unknown"),
                    onOptionSelected = { gender.value = it }
                )
            }

            Row {
                Text("Type: ")
                Spacer(modifier = Modifier.width(8.dp))
                DropdownMenuBox(
                    selected = type.value,
                    options = listOf("Electric", "Fire", "Water", "Grass", "Psychic", "Other"),
                    onOptionSelected = { type.value = it }
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isLegendary.value, onCheckedChange = { isLegendary.value = it })
                Text("Legendary")
            }

            Button(onClick = { imagePickerLauncher.launch("image/*") }) {
                Text("Select Pokémon Image")
            }

            selectedImageUri.value?.let { uri ->
                AsyncImage(
                    model = uri,
                    contentDescription = "Selected Pokémon Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(vertical = 8.dp)
                )
            }

            Button(onClick = {
                scope.launch {
                    val nameTrimmed = name.value.trim()
                    val levelInt = level.value.toIntOrNull()

                    var hasError = false

                    if (nameTrimmed.isEmpty()) {
                        nameError = "Name is required."
                        hasError = true
                    }

                    if (level.value.isEmpty()) {
                        levelError = "Level is required."
                        hasError = true
                    } else if (levelInt == null || levelInt < 1) {
                        levelError = "Level must be a valid number greater than 0."
                        hasError = true
                    }

                    if (hasError) return@launch

                    val alreadyExists = pokemonViewModel.pokemonExists(nameTrimmed)

                    if (!alreadyExists || existingPokemon != null) {
                        val newPokemon = Pokemon(
                            id = existingPokemon?.id ?: 0,
                            name = nameTrimmed,
                            type = type.value,
                            region = selectedRegion,
                            level = levelInt ?: 1,
                            gender = gender.value,
                            isLegendary = isLegendary.value,
                            notes = notes.value,
                            imageUri = selectedImageUri.value,
                            userId = pokemonViewModel.userId.value
                        )

                        if (existingPokemon != null) {
                            pokemonViewModel.updatePokemon(newPokemon)
                        } else {
                            pokemonViewModel.insertPokemon(newPokemon)
                        }

                        onDone()
                    } else {
                        snackbarHostState.showSnackbar("That Pokémon already exists.")
                    }
                }
            }) {
                Text("Save Pokémon")
            }
        }
    }
}

@Composable
fun DropdownMenuBox(
    selected: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(selected)
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
