package tj.abad.duobtms.app.inject

import android.content.Context
//import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ViewModelScoped
import dagger.hilt.components.SingletonComponent
import tj.abad.duobtms.data.local.store.DataStoreManager
//import io.github.shinhyo.brba.data.local.db.AppDatabase
//import io.github.shinhyo.brba.data.local.db.CharacterDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

//    @Provides
//    @Singleton
//    fun provideAppDatabase(@ApplicationContext appContext: Context): AppDatabase {
//        return Room.databaseBuilder(
//            appContext,
//            AppDatabase::class.java,
//            AppDatabase.NAME
//        ).build()
//    }
//
//    @Provides
//    @Singleton
//    fun provideCharacterDao(appDatabase: AppDatabase): CharacterDao = appDatabase.characterDao()

    @Provides
    @Singleton
    fun provideDataStoreManager(@ApplicationContext context: Context): DataStoreManager = DataStoreManager(context)

}
