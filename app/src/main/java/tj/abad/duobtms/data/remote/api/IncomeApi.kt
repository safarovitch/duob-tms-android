package tj.abad.duobtms.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Path
import tj.abad.duobtms.data.remote.model.*

interface IncomeApi {

    @GET("duobtms/warehouses")
    suspend fun getWarehouses(): WarehouseObj

    @GET("duobtms/clients")
    suspend fun getClients(): ClientObj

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
}