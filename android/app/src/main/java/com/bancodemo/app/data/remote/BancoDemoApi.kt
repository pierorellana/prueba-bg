package com.bancodemo.app.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface BancoDemoApi {

    // --- Sesión e inicio ---

    @POST("api/session/login")
    suspend fun login(@Body request: LoginRequestDto): LoginResponseDto

    @GET("api/home/overview")
    suspend fun getHomeOverview(): HomeOverviewDto

    @GET("api/home/offers")
    suspend fun getOffers(): ItemsResponseDto<OfferDto>

    @GET("api/home/notifications")
    suspend fun getNotifications(): ItemsResponseDto<NotificationDto>

    @GET("api/home/insights")
    suspend fun getInsights(): ItemsResponseDto<InsightDto>

    @GET("api/home/preferences")
    suspend fun getPreferences(): PreferencesDto

    // --- Cuenta y movimientos ---

    @GET("api/accounts/demo/summary")
    suspend fun getAccountSummary(): AccountSummaryDto

    @GET("api/accounts/demo/movements")
    suspend fun getMovements(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int,
        @Query("kind") kind: String,
    ): PagedResponseDto<MovementDto>

    @GET("api/movements/{id}")
    suspend fun getMovement(@Path("id") id: String): MovementDto

    // --- Transferencias programadas ---

    /** status: all | pending | canceled. 400 si el valor es desconocido. */
    @GET("api/scheduled-transfers")
    suspend fun getScheduledTransfers(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20,
        @Query("status") status: String = "all",
    ): PagedResponseDto<ScheduledTransferDto>

    /** 404 si no existe. */
    @GET("api/scheduled-transfers/{id}")
    suspend fun getScheduledTransfer(@Path("id") id: String): ScheduledTransferDto

    /** 201 con la transferencia creada; 400 VALIDATION_ERROR si el cuerpo no es válido. */
    @POST("api/scheduled-transfers")
    suspend fun createScheduledTransfer(@Body request: CreateScheduledTransferRequestDto): ScheduledTransferDto

    /** 200 con la transferencia cancelada; 404 si no existe; 409 si ya estaba cancelada. */
    @POST("api/scheduled-transfers/{id}/cancel")
    suspend fun cancelScheduledTransfer(@Path("id") id: String): ScheduledTransferDto
}
