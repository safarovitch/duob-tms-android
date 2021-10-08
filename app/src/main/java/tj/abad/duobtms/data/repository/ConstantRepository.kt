package tj.abad.duobtms.data.repository

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import timber.log.Timber
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.api.ConstantApi
import tj.abad.duobtms.data.remote.model.*
import java.util.*

open class ConstantRepository(
    private val api: ConstantApi,
    private val db: AppDatabase,
    private val dataStoreManager: DataStoreManager,
    private val context: Context
) {

    fun syncConstants() {
        runBlocking {
            val lastPoint = dataStoreManager.constantsLastPoint.first()
            getNewClients(lastPoint)
            getNewCargoTypes(lastPoint)
            getNewCustomCodes(lastPoint)
//            getNewEmployees(lastPoint) //enable if there is need of employee
            getNewProducts(lastPoint)
            getNewProviders(lastPoint)
            getNewTariffs(lastPoint)
            getNewWarehouses(lastPoint)
            dataStoreManager.storeValue(longPreferencesKey("constants_last_point"), Date().time)
        }
    }
    private fun getNewClients(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val clients = api.getClients(lastPoint)
            db.clientDao().insertAll(clients.map { it.toEntity() })
        }
    }

    private fun getNewProviders(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val providers = api.getProviders(lastPoint)
            db.providerDao().insertAll(providers.map { it.toEntity() })
        }
    }

    private fun getNewProducts(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val products = api.getProducts(lastPoint)
            db.productDao().insertAll(products.map { it.toEntity() })
        }
    }

    private fun getNewWarehouses(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val warehouses = api.getWarehouses(lastPoint)
            db.warehouseDao().insertAll(warehouses.map { it.toEntity() })
        }
    }

    private fun getNewCargoTypes(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val cargoTypes = api.getCargoTypes(lastPoint)
            db.cargoTypeDao().insertAll(cargoTypes.map { it.toEntity() })
        }
    }

    private fun getNewTariffs(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val tariffs = api.getTariffs(lastPoint)
            db.tariffDao().insertAll(tariffs.map { it.toEntity() })
        }
    }

    private fun getNewCustomCodes(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val customsCodes = api.getCustomsCodes(lastPoint)
            db.customsCodeDao().insertAll(customsCodes.map { it.toEntity() })
        }
    }

    private fun getNewEmployees(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val employees = api.getEmployees(lastPoint)
            db.employeeDao().insertAll(employees.map { it.toEntity() })
        }
    }


    fun getClientList(): List<Client> {
        return db.clientDao().getAll().map { it.toDto() }
    }

    fun getProviderList(): List<Provider> {
        return db.providerDao().getAll().map { it.toDto() }
    }

    fun getCargoTypesList(): List<CargoType> {
        return db.cargoTypeDao().getAll().map { it.toDto() }
    }

    fun getProductList(): List<Product> {
        return db.productDao().getAll().map { it.toDto() }
    }

    fun getTariffList(): List<Tariff> {
        return db.tariffDao().getAll().map { it.toDto() }
    }

    fun getCustomsCodeList(): List<CustomsCode> {
        return db.customsCodeDao().getAll().map { it.toDto() }
    }

    fun getWarehouseList(): List<Warehouse> {
        return db.warehouseDao().getAll().map { it.toDto() }
    }


}