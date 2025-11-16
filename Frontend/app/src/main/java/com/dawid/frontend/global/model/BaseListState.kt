package com.dawid.frontend.global.model

open class BaseListState<T>(
    val data: List<T>,
    val needRefresh: Boolean,
    val selectedSort: String,
    val selectedFilter: String,
    override val loading: Boolean,
    override val error: Boolean,
    override val success: Boolean

) : BaseState(loading = loading, error = error, success = success)
