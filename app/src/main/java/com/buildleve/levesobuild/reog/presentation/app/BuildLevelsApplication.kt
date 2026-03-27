package com.buildleve.levesobuild.reog.presentation.app

import android.app.Application
import android.content.Context
import android.util.Log
import android.view.WindowManager
import androidx.room.Room
import com.appsflyer.AppsFlyerConversionListener
import com.appsflyer.AppsFlyerLib
import com.appsflyer.attribution.AppsFlyerRequestListener
import com.appsflyer.deeplink.DeepLink
import com.appsflyer.deeplink.DeepLinkListener
import com.appsflyer.deeplink.DeepLinkResult
import com.buildleve.levesobuild.data.db.AppDatabase
import com.buildleve.levesobuild.data.preferences.UserPreferences
import com.buildleve.levesobuild.data.repository.AppRepository
import com.buildleve.levesobuild.reog.presentation.di.buildLevelsModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.awaitResponse
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query


sealed interface BuildLevelsAppsFlyerState {
    data object BuildLevelsDefault : BuildLevelsAppsFlyerState
    data class BuildLevelsSuccess(val buildLevelsData: MutableMap<String, Any>?) :
        BuildLevelsAppsFlyerState

    data object BuildLevelsError : BuildLevelsAppsFlyerState
}

interface BuildLevelsAppsApi {
    @Headers("Content-Type: application/json")
    @GET(BUILD_LEVELS_LIN)
    fun buildLevelsGetClient(
        @Query("devkey") devkey: String,
        @Query("device_id") deviceId: String,
    ): Call<MutableMap<String, Any>?>
}

private const val BUILD_LEVELS_APP_DEV = "NxiBAoNNHjhYXUksGSsFaS"
private const val BUILD_LEVELS_LIN = "com.buildleve.levesobuild"

val Context.appRepository: AppRepository
    get() = (applicationContext as BuildLevelsApplication).repository

val Context.userPreferences: UserPreferences
    get() = (applicationContext as BuildLevelsApplication).userPreferences

class BuildLevelsApplication : Application() {


    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "buildlevels.db"
        ).build()
    }

    val repository: AppRepository by lazy { AppRepository(database) }
    val userPreferences: UserPreferences by lazy { UserPreferences(applicationContext) }

    private var buildLevelsIsResumed = false
    ///////
    private var buildLevelsConversionTimeoutJob: Job? = null
    private var buildLevelsDeepLinkData: MutableMap<String, Any>? = null

    override fun onCreate() {
        super.onCreate()

        CoroutineScope(Dispatchers.IO).launch {
            repository.initializeDefaultTools()
        }

        val appsflyer = AppsFlyerLib.getInstance()
        buildLevelsSetDebufLogger(appsflyer)
        buildLevelsMinTimeBetween(appsflyer)

        AppsFlyerLib.getInstance().subscribeForDeepLink(object : DeepLinkListener {
            override fun onDeepLinking(p0: DeepLinkResult) {
                when (p0.status) {
                    DeepLinkResult.Status.FOUND -> {
                        buildLevelsExtractDeepMap(p0.deepLink)
                        Log.d(BUILD_LEVELS_MAIN_TAG, "onDeepLinking found: ${p0.deepLink}")

                    }

                    DeepLinkResult.Status.NOT_FOUND -> {
                        Log.d(BUILD_LEVELS_MAIN_TAG, "onDeepLinking not found: ${p0.deepLink}")
                    }

                    DeepLinkResult.Status.ERROR -> {
                        Log.d(BUILD_LEVELS_MAIN_TAG, "onDeepLinking error: ${p0.error}")
                    }
                }
            }

        })


        appsflyer.init(
            BUILD_LEVELS_APP_DEV,
            object : AppsFlyerConversionListener {
                override fun onConversionDataSuccess(p0: MutableMap<String, Any>?) {
                    //////////
                    buildLevelsConversionTimeoutJob?.cancel()
                    Log.d(BUILD_LEVELS_MAIN_TAG, "onConversionDataSuccess: $p0")

                    val afStatus = p0?.get("af_status")?.toString() ?: "null"
                    if (afStatus == "Organic") {
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                delay(5000)
                                val api = buildLevelsGetApi(
                                    "https://gcdsdk.appsflyer.com/install_data/v4.0/",
                                    null
                                )
                                val response = api.buildLevelsGetClient(
                                    devkey = BUILD_LEVELS_APP_DEV,
                                    deviceId = buildLevelsGetAppsflyerId()
                                ).awaitResponse()

                                val resp = response.body()
                                Log.d(BUILD_LEVELS_MAIN_TAG, "After 5s: $resp")
                                if (resp?.get("af_status") == "Organic" || resp?.get("af_status") == null) {
                                    buildLevelsResume(
                                        BuildLevelsAppsFlyerState.BuildLevelsError
                                    )
                                } else {
                                    buildLevelsResume(
                                        BuildLevelsAppsFlyerState.BuildLevelsSuccess(
                                            resp
                                        )
                                    )
                                }
                            } catch (d: Exception) {
                                Log.d(BUILD_LEVELS_MAIN_TAG, "Error: ${d.message}")
                                buildLevelsResume(BuildLevelsAppsFlyerState.BuildLevelsError)
                            }
                        }
                    } else {
                        buildLevelsResume(
                            BuildLevelsAppsFlyerState.BuildLevelsSuccess(
                                p0
                            )
                        )
                    }
                }

                override fun onConversionDataFail(p0: String?) {
                    /////////
                    buildLevelsConversionTimeoutJob?.cancel()
                    Log.d(BUILD_LEVELS_MAIN_TAG, "onConversionDataFail: $p0")
                    buildLevelsResume(BuildLevelsAppsFlyerState.BuildLevelsError)
                }

                override fun onAppOpenAttribution(p0: MutableMap<String, String>?) {
                    Log.d(BUILD_LEVELS_MAIN_TAG, "onAppOpenAttribution")
                }

                override fun onAttributionFailure(p0: String?) {
                    Log.d(BUILD_LEVELS_MAIN_TAG, "onAttributionFailure: $p0")
                }
            },
            this
        )

        appsflyer.start(this, BUILD_LEVELS_APP_DEV, object :
            AppsFlyerRequestListener {
            override fun onSuccess() {
                Log.d(BUILD_LEVELS_MAIN_TAG, "AppsFlyer started")
            }

            override fun onError(p0: Int, p1: String) {
                Log.d(BUILD_LEVELS_MAIN_TAG, "AppsFlyer start error: $p0 - $p1")
            }
        })
        ///////////
        buildLevelsStartConversionTimeout()
        startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@BuildLevelsApplication)
            modules(
                listOf(
                    buildLevelsModule
                )
            )
        }
    }

    private fun buildLevelsExtractDeepMap(dl: DeepLink) {
        val map = mutableMapOf<String, Any>()
        dl.deepLinkValue?.let { map["deep_link_value"] = it }
        dl.mediaSource?.let { map["media_source"] = it }
        dl.campaign?.let { map["campaign"] = it }
        dl.campaignId?.let { map["campaign_id"] = it }
        dl.afSub1?.let { map["af_sub1"] = it }
        dl.afSub2?.let { map["af_sub2"] = it }
        dl.afSub3?.let { map["af_sub3"] = it }
        dl.afSub4?.let { map["af_sub4"] = it }
        dl.afSub5?.let { map["af_sub5"] = it }
        dl.matchType?.let { map["match_type"] = it }
        dl.clickHttpReferrer?.let { map["click_http_referrer"] = it }
        dl.getStringValue("timestamp")?.let { map["timestamp"] = it }
        dl.isDeferred?.let { map["is_deferred"] = it }
        for (i in 1..10) {
            val key = "deep_link_sub$i"
            dl.getStringValue(key)?.let {
                if (!map.containsKey(key)) {
                    map[key] = it
                }
            }
        }
        Log.d(BUILD_LEVELS_MAIN_TAG, "Extracted DeepLink data: $map")
        buildLevelsDeepLinkData = map
    }
    /////////////////

    private fun buildLevelsStartConversionTimeout() {
        buildLevelsConversionTimeoutJob = CoroutineScope(Dispatchers.Main).launch {
            delay(30000)
            if (!buildLevelsIsResumed) {
                Log.d(BUILD_LEVELS_MAIN_TAG, "TIMEOUT: No conversion data received in 30s")
                buildLevelsResume(BuildLevelsAppsFlyerState.BuildLevelsError)
            }
        }
    }

    private fun buildLevelsResume(state: BuildLevelsAppsFlyerState) {
        ////////////
        buildLevelsConversionTimeoutJob?.cancel()
        if (state is BuildLevelsAppsFlyerState.BuildLevelsSuccess) {
            val convData = state.buildLevelsData ?: mutableMapOf()
            val deepData = buildLevelsDeepLinkData ?: mutableMapOf()
            val merged = mutableMapOf<String, Any>().apply {
                putAll(convData)
                for ((key, value) in deepData) {
                    if (!containsKey(key)) {
                        put(key, value)
                    }
                }
            }
            if (!buildLevelsIsResumed) {
                buildLevelsIsResumed = true
                buildLevelsConversionFlow.value =
                    BuildLevelsAppsFlyerState.BuildLevelsSuccess(merged)
            }
        } else {
            if (!buildLevelsIsResumed) {
                buildLevelsIsResumed = true
                buildLevelsConversionFlow.value = state
            }
        }
    }

    private fun buildLevelsGetAppsflyerId(): String {
        val appsflyrid = AppsFlyerLib.getInstance().getAppsFlyerUID(this) ?: ""
        Log.d(BUILD_LEVELS_MAIN_TAG, "AppsFlyer: AppsFlyer Id = $appsflyrid")
        return appsflyrid
    }

    private fun buildLevelsSetDebufLogger(appsflyer: AppsFlyerLib) {
        appsflyer.setDebugLog(true)
    }

    private fun buildLevelsMinTimeBetween(appsflyer: AppsFlyerLib) {
        appsflyer.setMinTimeBetweenSessions(0)
    }

    private fun buildLevelsGetApi(url: String, client: OkHttpClient?): BuildLevelsAppsApi {
        val retrofit = Retrofit.Builder()
            .baseUrl(url)
            .client(client ?: OkHttpClient.Builder().build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return retrofit.create()
    }

    companion object {
        var buildLevelsInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
        val buildLevelsConversionFlow: MutableStateFlow<BuildLevelsAppsFlyerState> = MutableStateFlow(
            BuildLevelsAppsFlyerState.BuildLevelsDefault
        )
        var BUILD_LEVELS_FB_LI: String? = null
        const val BUILD_LEVELS_MAIN_TAG = "BuildLevelsMainTag"
    }
}