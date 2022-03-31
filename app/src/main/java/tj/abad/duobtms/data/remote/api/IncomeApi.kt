package tj.abad.duobtms.data.remote.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import tj.abad.duobtms.data.remote.model.Cargo
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.data.remote.model.Pages

interface IncomeApi {

    @GET("sync/income-cargos/count")
    suspend fun getIncomesCargosPages(
        @Query("lastPoint") lastPoint: Long
    ): Pages

    @GET("sync/cargos/count")
    suspend fun getCargosPages(
        @Query("lastPoint") lastPoint: Long
    ): Pages

    @GET("sync/income-cargos")
    suspend fun getIncomesCargos(
        @Query("lastPoint") lastPoint: Long,
        @Query("page") page: Int
    ): List<IncomeCargo>

    @GET("sync/cargos")
    suspend fun getCargos(
        @Query("lastPoint") lastPoint: Long,
        @Query("page") page: Int
    ): List<Cargo>

    @POST("sync/income-cargos")
    suspend fun postIncomeCargo(@Body body: List<IncomeCargo>): Any
}