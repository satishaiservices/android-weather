package `in`.satishyadav.vatavaranam.data.remote

import `in`.satishyadav.vatavaranam.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object NetworkClientFactory {

    const val USER_AGENT = "Vatavaranam/1.0.0 (Android; +https://www.satishyadav.in)"

    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    fun createUserAgentInterceptor(): Interceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .header("User-Agent", USER_AGENT)
            .build()
        chain.proceed(request)
    }

    fun createOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(createUserAgentInterceptor())
            .addInterceptor(logging)
            .build()
    }

    fun createForecastApi(
        baseUrl: String = ForecastApi.BASE_URL,
        client: OkHttpClient = createOkHttpClient()
    ): ForecastApi = buildRetrofit(baseUrl, client).create(ForecastApi::class.java)

    fun createAirQualityApi(
        baseUrl: String = AirQualityApi.BASE_URL,
        client: OkHttpClient = createOkHttpClient()
    ): AirQualityApi = buildRetrofit(baseUrl, client).create(AirQualityApi::class.java)

    fun createGeocodingApi(
        baseUrl: String = GeocodingApi.BASE_URL,
        client: OkHttpClient = createOkHttpClient()
    ): GeocodingApi = buildRetrofit(baseUrl, client).create(GeocodingApi::class.java)

    private fun buildRetrofit(baseUrl: String, client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
}
