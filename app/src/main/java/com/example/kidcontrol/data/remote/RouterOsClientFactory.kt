package com.example.kidcontrol.data.remote

import com.example.kidcontrol.BuildConfig
import com.example.kidcontrol.domain.model.RouterConfig
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import okhttp3.Credentials
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

class RouterOsClientFactory {

    @OptIn(ExperimentalSerializationApi::class)
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    }

    @Volatile
    private var cachedConfig: RouterConfig? = null

    @Volatile
    private var cachedApi: RouterOsApi? = null

    fun create(config: RouterConfig): RouterOsApi {
        val normalized = config.copy(baseUrl = config.normalizedBaseUrl())
        val existing = cachedApi
        if (existing != null && cachedConfig == normalized) {
            return existing
        }

        val okHttpBuilder = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val credentials = Credentials.basic(normalized.username, normalized.password)
                val request = chain.request().newBuilder()
                    .header("Authorization", credentials)
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }

        if (normalized.trustSelfSigned) {
            applyUnsafeTrust(okHttpBuilder)
        }

        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
                redactHeader("Authorization")
            }
            okHttpBuilder.addInterceptor(logging)
        }

        val contentType = "application/json".toMediaType()
        val api = Retrofit.Builder()
            .baseUrl(normalized.baseUrl)
            .client(okHttpBuilder.build())
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(RouterOsApi::class.java)

        cachedConfig = normalized
        cachedApi = api
        return api
    }

    fun invalidate() {
        cachedConfig = null
        cachedApi = null
    }

    private fun applyUnsafeTrust(builder: OkHttpClient.Builder) {
        val trustAllCerts = arrayOf<TrustManager>(
            object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) = Unit
                override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) = Unit
                override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
            }
        )
        val sslContext = SSLContext.getInstance("TLS").apply {
            init(null, trustAllCerts, SecureRandom())
        }
        builder.sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
        builder.hostnameVerifier { _, _ -> true }
    }
}
