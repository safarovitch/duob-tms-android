package tj.abad.duobtms.domain.repository

import tj.abad.duobtms.domain.model.User
import kotlinx.coroutines.flow.Flow

interface LoginRepository {
    fun loginUser(username: String, password: String): Flow<User>
}
