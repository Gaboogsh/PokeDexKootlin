package com.example.pokedex

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.pokedex.data.Pokemon
import com.example.pokedex.ui.screens.*
import com.example.pokedex.viewmodel.LoginViewModel
import com.example.pokedex.viewmodel.PokemonViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    loginViewModel: LoginViewModel,
    pokemonViewModel: PokemonViewModel
) {
    NavHost(navController = navController, startDestination = "home") {

        composable("home") {
            val userId by loginViewModel.userId.collectAsState()
            HomeScreen(
                userId = userId,
                pokemonViewModel = pokemonViewModel,
                navController = navController
            )

        }

        composable("pokedex") {
            PokedexScreen(
                pokemonViewModel = pokemonViewModel,
                navController = navController
            )
        }


        composable("settings") {
            val userId by loginViewModel.userId.collectAsState()

            SettingsScreen(
                navController = navController,
                pokemonViewModel = pokemonViewModel,
                loginViewModel = loginViewModel,
                userId = userId
            )
        }




        composable("add_edit") {
            val selected by pokemonViewModel.selectedPokemon.collectAsState()

            CreateEditPokemonScreen(
                pokemonViewModel = pokemonViewModel,
                existingPokemon = selected,
                onDone = {
                    pokemonViewModel.setSelectedPokemon(null)
                    navController.popBackStack()
                }
            )
        }



        composable("detail/{pokemonId}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("pokemonId")?.toIntOrNull()
            id?.let {
                DetailScreen(
                    pokemonId = it,
                    pokemonViewModel = pokemonViewModel,
                    navController = navController
                )
            }
        }
    }
}
