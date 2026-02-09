package com.dawid.frontend.global.cache

/**
 * Interface for any cache that can be cleared.
 */
interface Clearable {
    fun clear()
}

/**
 * Central registry for all in-memory caches.
 * Call CacheManager.clearAll() on logout to reset all cached data.
 */
object CacheManager {

    private val caches = mutableListOf<Clearable>()

    fun register(cache: Clearable) {
        if (cache !in caches) caches.add(cache)
    }

    fun clearAll() {
        caches.forEach { it.clear() }
    }
}
