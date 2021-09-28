
package tj.abad.duobtms.app.inject

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.api.IncomeApi
import tj.abad.duobtms.data.remote.api.LoginApi
import tj.abad.duobtms.data.remote.api.SyncApi
import tj.abad.duobtms.data.repository.IncomeRepository
import tj.abad.duobtms.data.repository.LoginRepositoryImpl
import tj.abad.duobtms.domain.repository.LoginRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideLoginRepository(api: LoginApi): LoginRepository = LoginRepositoryImpl(api)

    @Provides
    @Singleton
    fun provideIncomeRepository(api: IncomeApi, db: AppDatabase, dsm: DataStoreManager): IncomeRepository = IncomeRepository(api, db, dsm)

//    @Provides
//    @Singleton
//    fun provideSyncRepository(api: SyncApi, worker: ConstantsWorker): SyncRepository = SyncRepository(api, worker)
}
