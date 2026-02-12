package com.dawid.frontend.macro.service

import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.macro.DailyLog
import com.dawid.frontend.macro.DailyLogRequest
import com.dawid.frontend.macro.DataWrapper
import com.dawid.frontend.macro.FullDayLog
import com.dawid.frontend.macro.LogRecipeRequest
import com.dawid.frontend.macro.UserMacroGoals
import com.dawid.frontend.macro.UserMacroGoalsRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Retrofit service for macro-related API endpoints.
 */
interface MacroService {

    // --- User Goals ---

    @GET("user-goals/")
    suspend fun getGoals(): Response<PaginatedResponse<UserMacroGoals>>

    @POST("user-goals/")
    suspend fun createGoals(
        @Body body: UserMacroGoalsRequest
    ): Response<UserMacroGoals>

    @PATCH("user-goals/{id}/")
    suspend fun patchGoals(
        @Path("id") id: Int,
        @Body body: UserMacroGoalsRequest
    ): Response<UserMacroGoals>

    // --- Daily Logs ---

    @GET("daily-logs/by-date/{date}/")
    suspend fun getDailyLogsByDate(
        @Path("date") date: String
    ): Response<DataWrapper<List<DailyLog>>>

    @POST("daily-logs/")
    suspend fun createDailyLog(
        @Body body: DailyLogRequest
    ): Response<DailyLog>

    @DELETE("daily-logs/{id}/")
    suspend fun deleteDailyLog(
        @Path("id") id: Int
    ): Response<Unit>

    @POST("daily-logs/log-recipe/")
    suspend fun logRecipe(
        @Body body: LogRecipeRequest
    ): Response<DataWrapper<List<DailyLog>>>

    // --- Full Day Logs ---

    @GET("full-daily-log/day-log/{date}/")
    suspend fun getFullDayLogByDate(
        @Path("date") date: String
    ): Response<DataWrapper<FullDayLog>>

    @GET("full-daily-log/from/{dateFrom}/to/{dateTo}/")
    suspend fun getFullDayLogsByDateRange(
        @Path("dateFrom") dateFrom: String,
        @Path("dateTo") dateTo: String
    ): Response<DataWrapper<List<FullDayLog>>>
}
