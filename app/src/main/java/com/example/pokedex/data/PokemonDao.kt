package com.example.pokedex.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonDao {

    @Query("SELECT * FROM pokemon WHERE userId = :userId ORDER BY name ASC")
    fun getAllPokemon(userId: String): Flow<List<Pokemon>>

    @Query("SELECT * FROM pokemon WHERE id = :id")
    suspend fun getById(id: Int): Pokemon?

    @Query("SELECT * FROM pokemon WHERE name = :name AND userId = :userId LIMIT 1")
    suspend fun getPokemonByNameAndUser(name: String, userId: String): Pokemon?


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pokemon: Pokemon)

    @Update
    suspend fun update(pokemon: Pokemon)

    @Delete
    suspend fun delete(pokemon: Pokemon)

    @Query("""
        SELECT * FROM pokemon 
        WHERE userId = :userId 
        AND name LIKE '%' || :query || '%' 
        AND (:type IS NULL OR type = :type)
        AND (:gender IS NULL OR gender = :gender)
        AND (:legendaryFilter = 0 OR isLegendary = 1)
        ORDER BY name ASC
    """)
    fun searchAndFilter(
        userId: String,
        query: String,
        type: String?,
        gender: String?,
        legendaryFilter: Boolean
    ): Flow<List<Pokemon>>
}
