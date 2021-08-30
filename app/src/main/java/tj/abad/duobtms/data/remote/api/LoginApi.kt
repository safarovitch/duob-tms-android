package tj.abad.duobtms.data.remote.api

import retrofit2.http.*
import tj.abad.duobtms.domain.model.User
import tj.abad.duobtms.domain.model.UserRequest

interface LoginApi {

    @POST("duobtms/authenticate")
    suspend fun login(
        @Body credentials: UserRequest
        ): User

    @FormUrlEncoded
    @POST("duobtms/authenticate")
    suspend fun login1(
        @Field("username") username: String,
        @Field("") ds: String
        ): User

    @GET("duobtms/authenticate")
    suspend fun login1(
        @Query("size") size: Int
        ): User
}