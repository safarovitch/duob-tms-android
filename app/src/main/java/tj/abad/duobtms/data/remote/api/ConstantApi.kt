package tj.abad.duobtms.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Query
import tj.abad.duobtms.data.remote.model.*
import java.time.LocalDateTime

interface ConstantApi {
    @GET("sync/warehouses")
    suspend fun getWarehouses(@Query("lastPoint") lastPoint: Long): List<Warehouse>

    @GET("sync/clients")
    suspend fun getClients(@Query("lastPoint") lastPoint: Long): List<Client>

    @GET("sync/cargo-types")
    suspend fun getCargoTypes(@Query("lastPoint") lastPoint: Long): List<CargoType>

    @GET("sync/providers")
    suspend fun getProviders(@Query("lastPoint") lastPoint: Long): List<Provider>

    @GET("sync/tariffs")
    suspend fun getTariffs(@Query("lastPoint") lastPoint: Long): List<Tariff>

    @GET("sync/products")
    suspend fun getProducts(@Query("lastPoint") lastPoint: Long): List<Product>

    @GET("sync/employees")
    suspend fun getEmployees(@Query("lastPoint") lastPoint: Long): List<Employee>

    @GET("sync/customs-codes")
    suspend fun getCustomsCodes(@Query("lastPoint") lastPoint: Long): List<CustomsCode>

    @GET("sync/cargo-storages")
    suspend fun getCargoStorage(@Query("lastPoint") lastPoint: Long): List<CargoStorage>
}