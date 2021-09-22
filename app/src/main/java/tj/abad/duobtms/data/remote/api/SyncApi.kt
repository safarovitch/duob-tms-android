package tj.abad.duobtms.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Query
import tj.abad.duobtms.data.remote.model.WarehouseObj
import java.time.LocalDateTime

interface SyncApi {

    @GET("duobtms/sync/warehouses")
    suspend fun getWarehouses(@Query("updatedDate") updatedDate: LocalDateTime): WarehouseObj
}