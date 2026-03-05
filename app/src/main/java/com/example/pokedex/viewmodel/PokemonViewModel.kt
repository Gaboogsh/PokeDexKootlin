package com.example.pokedex.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.Pokemon
import com.example.pokedex.data.PokemonDatabase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PokemonViewModel(application: Application) : AndroidViewModel(application) {

    private val pokemonDao = PokemonDatabase.getDatabase(application).pokemonDao()

    private val _userId = MutableStateFlow("")
    val userId = _userId.asStateFlow()

    private val _selectedPokemon = MutableStateFlow<Pokemon?>(null)
    val selectedPokemon = _selectedPokemon.asStateFlow()

    fun setSelectedPokemon(pokemon: Pokemon?) {
        _selectedPokemon.value = pokemon
    }

    val allPokemon: StateFlow<List<Pokemon>> = _userId
        .flatMapLatest { userId ->
            if (userId.isNotEmpty()) pokemonDao.getAllPokemon(userId)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    private val _selectedType = MutableStateFlow<String?>(null)
    private val _selectedGender = MutableStateFlow<String?>(null)
    private val _legendaryOnly = MutableStateFlow(false)

    val filteredPokemon = combine(
        _searchQuery, _selectedType, _selectedGender, _legendaryOnly, _userId
    ) { query, type, gender, isLegendary, user ->
        Triple(query, type, gender) to Pair(isLegendary, user)
    }.flatMapLatest { (queryFilters, booleanUser) ->
        val (query, type, gender) = queryFilters
        val (legendary, user) = booleanUser

        pokemonDao.searchAndFilter(
            userId = user,
            query = query,
            type = type,
            gender = gender,
            legendaryFilter = legendary
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    fun setUserId(id: String) {
        _userId.value = id
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(type: String?, gender: String?, legendary: Boolean) {
        _selectedType.value = type
        _selectedGender.value = gender
        _legendaryOnly.value = legendary
    }

    fun insertPokemon(pokemon: Pokemon) {
        viewModelScope.launch {
            pokemonDao.insert(pokemon)
        }
    }

    fun updatePokemon(pokemon: Pokemon) {
        viewModelScope.launch {
            pokemonDao.update(pokemon)
        }
    }

    fun deletePokemon(pokemon: Pokemon) {
        viewModelScope.launch {
            pokemonDao.delete(pokemon)
        }
    }

    suspend fun pokemonExists(name: String): Boolean {
        return pokemonDao.getPokemonByNameAndUser(name, userId.value) != null
    }

    fun getRandomPokemon(): Pokemon? {
        return allPokemon.value.randomOrNull()
    }
}
