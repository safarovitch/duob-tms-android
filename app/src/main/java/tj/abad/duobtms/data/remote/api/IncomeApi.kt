package tj.abad.duobtms.data.remote.api

import retrofit2.http.*
import tj.abad.duobtms.data.local.db.EmployeeDao
import tj.abad.duobtms.data.remote.model.*

interface  IncomeApi {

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

    @GET("sync/income-cargos")
    suspend fun getIncomesCargos(@Query("lastPoint") lastPoint: Long): List<IncomeCargo>

    @POST("sync/income-cargos")
    suspend fun postIncomeCargo(@Body body: List<IncomeCargo>): Any
}