package tj.abad.duobtms.data.remote.api

import retrofit2.http.*
import tj.abad.duobtms.data.remote.model.Application

interface ApplicationApi {

    @GET("sync/applications")
    suspend fun getApplications(
        @Query("lastPoint") lastPoint: Long,
        @Query("warehouseId") warehouseId: Long
    ): List<Application>

    @POST("sync/applications")
    suspend fun postApplication(@Body body: Application): Any

    @PUT("sync/applications")
    suspend fun updateApplication(@Body body: Application): Any
}