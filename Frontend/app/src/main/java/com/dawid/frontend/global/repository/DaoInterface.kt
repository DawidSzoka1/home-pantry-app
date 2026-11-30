package com.dawid.frontend.global.repository

interface DaoInterface<T> {
    fun getAll(): List<T>
    fun update(item: T): T
    fun create(item: T): T
    fun getItemById(pk: String): T
    fun search(input: String): List<T>
}