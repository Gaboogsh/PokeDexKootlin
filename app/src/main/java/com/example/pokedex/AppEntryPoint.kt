package com.example.pokedex

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pokedex.ui.components.MainScaffold
import com.example.pokedex.ui.screens.LoginScreen
import com.example.pokedex.viewmodel.LoginViewModel
import com.example.pokedex.viewmodel.PokemonViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue




@Composable
fun AppEntryPoint() {
    val loginViewModel: LoginViewModel = viewModel()
    val pokemonViewModel: PokemonViewModel = viewModel()

    val isLoggedIn by loginViewModel.isLoggedIn.collectAsState()
    val userId by loginViewModel.userId.collectAsState()

    if (isLoggedIn) {
        pokemonViewModel.setUserId(userId)
        MainScaffold(
            loginViewModel = loginViewModel,
            pokemonViewModel = pokemonViewModel
        )
    } else {
        LoginScreen(
            loginViewModel = loginViewModel,
            onLoginSuccess = {}
        )
    }
}

