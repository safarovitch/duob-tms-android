package tj.abad.duobtms.data.remote.api

import retrofit2.http.*
import tj.abad.duobtms.data.remote.model.*

interface  IncomeApi {

    @GET("duobtms/warehouses")
    suspend fun getWarehouses(): WarehouseObj

    @GET("duobtms/sync/clients")
    suspend fun getClients(@Query("lastPoint") lastPoint: Long): Page<Client>

    @GET("duobtms/cargos-types")
    suspend fun getCargoTypes(): CargoTypeObj

    @GET("duobtms/providers")
    suspend fun getProviders(): ProviderObj

    @GET("duobtms/tariffs")
    suspend fun getTariffs(): TariffObj

    @GET("duobtms/products/all")
    suspend fun getProducts(): List<Product>

    @GET("duobtms/customs-codes")
    suspend fun getCustomsCodes(): CustomsCodeObj

    @POST("duobtms/sync/income-cargos")
    suspend fun postIncomeCargo(@Body body: List<IncomeCargo>): Any
}