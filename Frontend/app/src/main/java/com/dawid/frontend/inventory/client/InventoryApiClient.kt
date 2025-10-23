package com.dawid.frontend.inventory.client

import android.content.Context
import com.dawid.frontend.global.apiTools.createRetrofit
import com.dawid.frontend.global.apiTools.RequestConstants
import com.dawid.frontend.inventory.service.InventoryService

object InventoryApiClient {
    fun provideInventoryClient(context: Context): InventoryService {
        return createRetrofit(
            RequestConstants.InventoryApi.URL,
            context
        ).create(InventoryService::class.java)
    }
}