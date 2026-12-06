package shop.jokerx.qbank.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import shop.jokerx.qbank.BuildConfig
import shop.jokerx.qbank.core.network.*
import shop.jokerx.qbank.data.local.QbankDatabase
import shop.jokerx.qbank.data.remote.QbankV1ApiService
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context,
        bearerAuthInterceptor: BearerAuthInterceptor,
        rotatingTokenAuthenticator: RotatingTokenAuthenticator,
        rateLimitInterceptor: RateLimitInterceptor,
        connectivityMonitor: ConnectivityMonitor
    ): OkHttpClient {
        val cache = Cache(File(context.cacheDir, "qbank_v1_http_cache"), BuildConfig.HTTP_CACHE_BYTES)
        val builder = OkHttpClient.Builder()
            .cache(cache)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .authenticator(rotatingTokenAuthenticator)
            .addInterceptor(bearerAuthInterceptor)
            .addInterceptor(OfflineCacheInterceptor { connectivityMonitor.isCurrentlyOnline() })
            .addInterceptor(rateLimitInterceptor)

        if (BuildConfig.DEBUG) {
            builder.addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        }
        return builder.build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun provideApi(retrofit: Retrofit): QbankV1ApiService = retrofit.create(QbankV1ApiService::class.java)

    @Provides
    @Singleton
    fun provideDb(@ApplicationContext context: Context): QbankDatabase =
        Room.databaseBuilder(context, QbankDatabase::class.java, "qbank_v1.db")
            .fallbackToDestructiveMigration()
            .build()
}
