package tj.abad.duobtms.data.remote.api

import retrofit2.http.*
import tj.abad.duobtms.data.local.db.EmployeeDao
import tj.abad.duobtms.data.remote.model.*

interface  IncomeApi {

    @GET("duobtms/sync/warehouses")
    suspend fun getWarehouses(@Query("lastPoint") lastPoint: Long): List<Warehouse>

    @GET("duobtms/sync/clients")
    suspend fun getClients(@Query("lastPoint") lastPoint: Long): List<Client>

    @GET("duobtms/sync/cargos-types")
    suspend fun getCargoTypes(@Query("lastPoint") lastPoint: Long): List<CargoType>

    @GET("duobtms/sync/providers")
    suspend fun getProviders(@Query("lastPoint") lastPoint: Long): List<Provider>

    @GET("duobtms/sync/tariffs")
    suspend fun getTariffs(@Query("lastPoint") lastPoint: Long): List<Tariff>

    @GET("duobtms/sync/products")
    suspend fun getProducts(@Query("lastPoint") lastPoint: Long): List<Product>

    @GET("duobtms/sync/employees")
    suspend fun getEmployees(@Query("lastPoint") lastPoint: Long): List<Employee>

    @GET("duobtms/sync/customs-codes")
    suspend fun getCustomsCodes(@Query("lastPoint") lastPoint: Long): List<CustomsCode>

    @GET("duobtms/sync/income-cargos")
    suspend fun getIncomesCargos(@Query("lastPoint") lastPoint: Long): List<IncomeCargo>

    @POST("duobtms/sync/income-cargos")
    suspend fun postIncomeCargo(@Body body: List<IncomeCargo>): Any
}