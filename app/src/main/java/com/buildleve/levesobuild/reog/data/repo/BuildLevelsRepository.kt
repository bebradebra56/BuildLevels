package com.buildleve.levesobuild.reog.data.repo

import android.util.Log
import com.buildleve.levesobuild.reog.domain.model.BuildLevelsEntity
import com.buildleve.levesobuild.reog.domain.model.BuildLevelsParam
import com.buildleve.levesobuild.reog.presentation.app.BuildLevelsApplication.Companion.BUILD_LEVELS_MAIN_TAG
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import okhttp3.OkHttpClient
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.awaitResponse
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface BuildLevelsApi {
    @Headers("Content-Type: application/json")
    @POST("config.php")
    fun buildLevelsGetClient(
        @Body jsonString: JsonObject,
    ): Call<BuildLevelsEntity>
}


private const val BUILD_LEVELS_MAIN = "https://buiildlevels.com/"
class BuildLevelsRepository {

    suspend fun buildLevelsGetClient(
        buildLevelsParam: BuildLevelsParam,
        buildLevelsConversion: MutableMap<String, Any>?
    ): BuildLevelsEntity? {
        val gson = Gson()
        val api = buildLevelsGetApi(BUILD_LEVELS_MAIN, null)

        val buildLevelsJsonObject = gson.toJsonTree(buildLevelsParam).asJsonObject
        buildLevelsConversion?.forEach { (key, value) ->
            val element: JsonElement = gson.toJsonTree(value)
            buildLevelsJsonObject.add(key, element)
        }
        return try {
            val buildLevelsRequest: Call<BuildLevelsEntity> = api.buildLevelsGetClient(
                jsonString = buildLevelsJsonObject,
            )
            val buildLevelsResult = buildLevelsRequest.awaitResponse()
            Log.d(BUILD_LEVELS_MAIN_TAG, "Retrofit: Result code: ${buildLevelsResult.code()}")
            if (buildLevelsResult.code() == 200) {
                Log.d(BUILD_LEVELS_MAIN_TAG, "Retrofit: Get request success")
                Log.d(BUILD_LEVELS_MAIN_TAG, "Retrofit: Code = ${buildLevelsResult.code()}")
                Log.d(BUILD_LEVELS_MAIN_TAG, "Retrofit: ${buildLevelsResult.body()}")
                buildLevelsResult.body()
            } else {
                null
            }
        } catch (e: java.lang.Exception) {
            Log.d(BUILD_LEVELS_MAIN_TAG, "Retrofit: Get request failed")
            Log.d(BUILD_LEVELS_MAIN_TAG, "Retrofit: ${e.message}")
            null
        }
    }


    private fun buildLevelsGetApi(url: String, client: OkHttpClient?) : BuildLevelsApi {
        val retrofit = Retrofit.Builder()
            .baseUrl(url)
            .client(client ?: OkHttpClient.Builder().build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return retrofit.create()
    }


}
