package com.dawid.frontend.global.cache

interface Clearable {
    fun clear()
}

object CacheManager {

    private val caches = mutableListOf<Clearable>()

    fun register(cache: Clearable) {
        if (cache !in caches) caches.add(cache)
    }

    fun clearAll() {
        caches.forEach { it.clear() }
    }
}
