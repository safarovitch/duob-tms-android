package tj.abad.duobtms.data.remote.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import tj.abad.duobtms.data.remote.model.Cargo
import tj.abad.duobtms.data.remote.model.IncomeCargo

interface IncomeApi {

    @GET("sync/income-cargos")
    suspend fun getIncomesCargos(
        @Query("lastPoint") lastPoint: Long
    ): List<IncomeCargo>

    @GET("sync/cargos")
    suspend fun getCargos(
        @Query("lastPoint") lastPoint: Long
    ): List<Cargo>

    @POST("sync/income-cargos")
    suspend fun postIncomeCargo(@Body body: List<IncomeCargo>): Any
}