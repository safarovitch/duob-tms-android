package tj.abad.duobtms.domain.model

import androidx.compose.runtime.Immutable
import com.google.gson.annotations.SerializedName

@Immutable
data class User(
    val userId: Long = -1,
    val name: String = "",
    val avatar: String = "",
    val roles: List<String> = listOf(),
    val jwt: String = "",
    val warehouseId: Long? = null
)

@Immutable
data class UserRequest(
    val username: String = "",
    val password: String = ""
)
