package tj.abad.duobtms.domain.usecase

import tj.abad.duobtms.domain.model.User
import tj.abad.duobtms.domain.repository.LoginRepository
import kotlinx.coroutines.flow.Flow


class LoginUserUseCase(private val repo: LoginRepository) {
    fun execute(username: String, password: String): Flow<User> = repo.loginUser(username, password)
}
