package tj.abad.duobtms.data.remote.api

import retrofit2.http.*
import tj.abad.duobtms.data.local.db.EmployeeDao
import tj.abad.duobtms.data.remote.model.*

interface  IncomeApi {

    @GET("sync/income-cargos")
    suspend fun getIncomesCargos(@Query("lastPoint") lastPoint: Long): List<IncomeCargo>

    @POST("sync/income-cargos")
    suspend fun postIncomeCargo(@Body body: List<IncomeCargo>): Any
}