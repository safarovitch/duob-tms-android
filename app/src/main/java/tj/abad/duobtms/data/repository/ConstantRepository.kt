package tj.abad.duobtms.data.repository

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.api.ConstantApi
import tj.abad.duobtms.data.remote.model.*

open class ConstantRepository(
    private val api: ConstantApi,
    private val db: AppDatabase,
    private val dataStoreManager: DataStoreManager,
    private val context: Context
) {

    fun syncConstants() {
        runBlocking(Dispatchers.IO) {
            dataStoreManager.storeValue(DataStoreManager.IS_LOADING, true)
            val lastPoint = dataStoreManager.constantsLastPoint.first()
            var newLastPoint = 0L

            val clients = getNewClients(lastPoint)
            if (clients.isNotEmpty() && newLastPoint < clients.last().syncDate) newLastPoint =
                clients.last().syncDate
            val cargoTypes = getNewCargoTypes(lastPoint)
            if (cargoTypes.isNotEmpty() && newLastPoint < cargoTypes.last().syncDate) newLastPoint =
                cargoTypes.last().syncDate
            val customsCodes = getNewCustomCodes(lastPoint)
            if (customsCodes.isNotEmpty() && newLastPoint < customsCodes.last().syncDate) newLastPoint =
                customsCodes.last().syncDate
//            getNewEmployees(lastPoint) //enable if there is need of employee
            val products = getNewProducts(lastPoint)
            if (products.isNotEmpty() && newLastPoint < products.last().syncDate) newLastPoint =
                products.last().syncDate
            val providers = getNewProviders(lastPoint)
            if (providers.isNotEmpty() && newLastPoint < providers.last().syncDate) newLastPoint =
                providers.last().syncDate
            val tariffs = getNewTariffs(lastPoint)
            if (tariffs.isNotEmpty() && newLastPoint < tariffs.last().syncDate) newLastPoint =
                tariffs.last().syncDate
            val warehouses = getNewWarehouses(lastPoint)
            if (warehouses.isNotEmpty() && newLastPoint < warehouses.last().syncDate) newLastPoint =
                warehouses.last().syncDate

            val cargoStorage = getNewCargoStorages(lastPoint)
            if (cargoStorage.isNotEmpty() && newLastPoint < cargoStorage.last().syncDate) newLastPoint =
                cargoStorage.last().syncDate

            dataStoreManager.storeValue(
                longPreferencesKey("constants_last_point"),
                newLastPoint
            )
            dataStoreManager.storeValue(DataStoreManager.IS_LOADING, false)
        }
        runBlocking(Dispatchers.IO) {
            db.cargoStorageDao().deleteArchived()
        }
    }

    private fun getNewClients(lastPoint: Long): List<Client> {
        return runBlocking(Dispatchers.IO) {
            val clients = api.getClients(lastPoint)
            db.clientDao().insertAll(clients.map { it.toEntity() })
            clients
        }
    }

    private fun getNewProviders(lastPoint: Long): List<Provider> {
        return runBlocking(Dispatchers.IO) {
            val providers = api.getProviders(lastPoint)
            db.providerDao().insertAll(providers.map { it.toEntity() })
            providers
        }
    }

    private fun getNewProducts(lastPoint: Long): List<Product> {
        return runBlocking(Dispatchers.IO) {
            val products = api.getProducts(lastPoint)
            db.productDao().insertAll(products.map { it.toEntity() })
            products
        }
    }

    private fun getNewWarehouses(lastPoint: Long): List<Warehouse> {
        return runBlocking(Dispatchers.IO) {
            val warehouses = api.getWarehouses(lastPoint)
            db.warehouseDao().insertAll(warehouses.map { it.toEntity() })
            warehouses
        }
    }

    private fun getNewCargoStorages(lastPoint: Long): List<CargoStorage> {
        return runBlocking(Dispatchers.IO) {
            val storages = api.getCargoStorage(lastPoint)
            db.cargoStorageDao().insertAll(storages.map { it.toEntity() })
            storages
        }
    }

    private fun getNewCargoTypes(lastPoint: Long): List<CargoType> {
        return runBlocking(Dispatchers.IO) {
            val cargoTypes = api.getCargoTypes(lastPoint)
            db.cargoTypeDao().insertAll(cargoTypes.map { it.toEntity() })
            cargoTypes
        }
    }

    private fun getNewTariffs(lastPoint: Long): List<Tariff> {
        return runBlocking(Dispatchers.IO) {
            val tariffs = api.getTariffs(lastPoint)
            db.tariffDao().insertAll(tariffs.map { it.toEntity() })
            tariffs
        }
    }

    private fun getNewCustomCodes(lastPoint: Long): List<CustomsCode> {
        return runBlocking(Dispatchers.IO) {
            val customsCodes = api.getCustomsCodes(lastPoint)
            db.customsCodeDao().insertAll(customsCodes.map { it.toEntity() })
            customsCodes
        }
    }

    private fun getNewEmployees(lastPoint: Long): List<Employee> {
        return runBlocking(Dispatchers.IO) {
            val employees = api.getEmployees(lastPoint)
            db.employeeDao().insertAll(employees.map { it.toEntity() })
            employees
        }
    }


    suspend fun getClientList(code: String): List<Client> {
        return db.clientDao().getAll(code).map { it.toDto() }
    }

    suspend fun getProviderList(code: String): List<Provider> {
        return db.providerDao().getAll(code).map { it.toDto() }
    }

    suspend fun getCargoTypesList(): List<CargoType> {
        return db.cargoTypeDao().getAll().map { it.toDto() }
    }

    suspend fun getProductList(title: String): List<Product> {
        return db.productDao().getAll(title).map { it.toDto() }
    }

    suspend fun getTariffList(): List<Tariff> {
        return db.tariffDao().getAll().map { it.toDto() }
    }

    suspend fun getCustomsCodeList(): List<CustomsCode> {
        return db.customsCodeDao().getAll().map { it.toDto() }
    }

    suspend fun getWarehouseList(): List<Warehouse> {
        return db.warehouseDao().getAll().map { it.toDto() }
    }
}