package tj.abad.duobtms.data.remote.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import tj.abad.duobtms.data.remote.model.Application

interface ApplicationApi {

    @GET("sync/applications")
    suspend fun getApplications(
        @Query("lastPoint") lastPoint: Long,
        @Query("warehouseId") warehouseId: Long
    ): List<Application>

    @POST("sync/application")
    suspend fun postApplication(@Body body: List<Application>): Any
}