package tj.abad.duobtms.app.inject

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import tj.abad.duobtms.domain.repository.LoginRepository
import tj.abad.duobtms.domain.usecase.LoginUserUseCase

@Module
@InstallIn(ViewModelComponent::class)
object UseCaseModule {

    @Provides
    @ViewModelScoped
    fun provideLoginUserUseCase(repo: LoginRepository) = LoginUserUseCase(repo)

//    @Provides
//    @ViewModelScoped
//    fun provideGetFavoriteListUseCase(repo: CharactersRepository) = GetFavoriteListUseCase(repo)
//
//    @Provides
//    @ViewModelScoped
//    fun provideGetCharacterUseCase(repo: CharactersRepository) = GetCharacterUseCase(repo)
//
//    @Provides
//    @ViewModelScoped
//    fun provideAddFavoriteToListUseCase(repo: CharactersRepository) = AddFavoriteToListUseCase(repo)
//
//    @Provides
//    @ViewModelScoped
//    fun provideUpdateFavoriteUseCase(repo: CharactersRepository) = UpdateFavoriteUseCase(repo)
}
