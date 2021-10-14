package tj.abad.duobtms.data.remote.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import tj.abad.duobtms.data.remote.model.IncomeCargo

interface IncomeApi {

    @GET("sync/income-cargos")
    suspend fun getIncomesCargos(
        @Query("lastPoint") lastPoint: Long,
        @Query("warehouseId") warehouseId: Long
    ): List<IncomeCargo>

    @POST("sync/income-cargos")
    suspend fun postIncomeCargo(@Body body: List<IncomeCargo>): Any
}