package com.cikal.bkksmkn6.data

import android.content.Context

object FavoriteStore {

    private const val PREF_NAME = "favorite_jobs"
    private const val KEY_FAVORITES = "favorites_ids"

    private fun getPreferences(context: Context) =
        context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

    fun getFavorites(context: Context): Set<Int> {
        val saved = getPreferences(context)
            .getStringSet(KEY_FAVORITES, emptySet())
            ?: emptySet()

        return saved.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun isFavorite(context: Context, jobId: Int): Boolean {
        return getFavorites(context).contains(jobId)
    }

    fun addFavorites(context: Context, jobId: Int) {
        val favorites  = getFavorites(context).toMutableSet()
        favorites.add(jobId)

        getPreferences(context).edit()
            .putStringSet(
                KEY_FAVORITES,
                favorites.map { it.toString() }.toSet()
            )
            .apply()
    }

    fun removeFavorite(context: Context, jobId: Int) {
        val favorites =  getFavorites(context).toMutableSet()
        favorites.remove(jobId)

        getPreferences(context).edit()
            .putStringSet(
                KEY_FAVORITES,
                favorites.map { it.toString() }.toSet()
            )
            .apply()
    }

    fun toggleFavorite(context: Context, jobId: Int): Boolean {
        return if (isFavorite(context, jobId)) {
            removeFavorite(context, jobId)
            false
        } else {
            addFavorites(context, jobId)
            true
        }
    }
}