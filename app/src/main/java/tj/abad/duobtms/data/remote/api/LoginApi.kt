package tj.abad.duobtms.data.remote.api

import retrofit2.http.*
import tj.abad.duobtms.domain.model.User
import tj.abad.duobtms.domain.model.UserRequest

interface LoginApi {

    @FormUrlEncoded
    @POST("authenticate")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
        ): User
}