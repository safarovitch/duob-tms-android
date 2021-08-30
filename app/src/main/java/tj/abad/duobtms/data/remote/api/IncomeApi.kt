package tj.abad.duobtms.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Path

interface IncomeApi {

    @GET("/cargos")
    suspend fun getWarehouseCargos(): List<String>
}