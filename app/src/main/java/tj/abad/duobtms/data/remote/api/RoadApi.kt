package tj.abad.duobtms.data.remote.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Query
import tj.abad.duobtms.data.remote.model.Cargo
import tj.abad.duobtms.data.remote.model.Road

interface RoadApi {

    @GET("sync/roads")
    suspend fun getRoads(@Query("lastPoint") lastPoint: Long): List<Road>

    @PUT("sync/cargos")
    suspend fun updateCargo(@Body body: Cargo)
}