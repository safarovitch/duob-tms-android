package tj.abad.duobtms.data.remote.api

import retrofit2.http.*
import tj.abad.duobtms.data.remote.model.Cargo
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.data.remote.model.Road

interface RoadApi {

    @GET("sync/roads")
    suspend fun getRoads(@Query("lastPoint") lastPoint: Long): List<Road>

    @PUT("sync/cargos")
    suspend fun updateCargo(@Body body: Cargo)
    @PUT("sync/income-cargos")
    suspend fun updateIncomeCargo(@Body body: IncomeCargo)

    @GET("sync/roads/{id}/status")
    suspend fun updateRoadStatus(@Path("id") id: Long)
}