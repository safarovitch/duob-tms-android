
package tj.abad.duobtms.app.inject

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.api.IncomeApi
import tj.abad.duobtms.data.remote.api.LoginApi
import tj.abad.duobtms.data.remote.api.ConstantApi
import tj.abad.duobtms.data.remote.api.RoadApi
import tj.abad.duobtms.data.repository.IncomeRepository
import tj.abad.duobtms.data.repository.LoginRepositoryImpl
import tj.abad.duobtms.data.repository.ConstantRepository
import tj.abad.duobtms.data.repository.RoadRepository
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
    fun provideIncomeRepository(api: IncomeApi, db: AppDatabase, dsm: DataStoreManager, @ApplicationContext cnt: Context): IncomeRepository = IncomeRepository(api, db, dsm, cnt)

    @Provides
    @Singleton
    fun provideConstantRepository(api: ConstantApi, db: AppDatabase, dsm: DataStoreManager, @ApplicationContext cnt: Context): ConstantRepository = ConstantRepository(api, db, dsm, cnt)

    @Provides
    @Singleton
    fun provideRoadRepository(api: RoadApi, db: AppDatabase, dsm: DataStoreManager, @ApplicationContext cnt: Context): RoadRepository = RoadRepository(api, db, dsm, cnt)
}
