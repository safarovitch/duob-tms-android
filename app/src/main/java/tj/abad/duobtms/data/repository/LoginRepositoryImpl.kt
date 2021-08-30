package tj.abad.duobtms.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import tj.abad.duobtms.data.remote.api.LoginApi
import tj.abad.duobtms.domain.model.User
import tj.abad.duobtms.domain.model.UserRequest
import tj.abad.duobtms.domain.repository.LoginRepository

open class LoginRepositoryImpl(private val api: LoginApi): LoginRepository {
    override fun loginUser(username: String, password: String): Flow<User> = flow { emit(api.login(
        UserRequest(username, password)
    )) }
}