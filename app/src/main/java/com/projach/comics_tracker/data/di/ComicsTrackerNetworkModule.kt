package com.projach.comics_tracker.data.di

import com.projach.comics_tracker.BuildConfig
import com.projach.comics_tracker.domain.BASE_URL
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideBaseOkHttpClient(): OkHttpClient {
        val builder = OkHttpClient.Builder().readTimeout(
            60,
            TimeUnit.SECONDS
        ) //remove after migrating services and they dont have to sleep

        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
                redactHeader("Authorization")
            }
            builder.addInterceptor(logging)
        }

        return builder.build()
    }
}

private val json = Json { ignoreUnknownKeys = true }

internal fun OkHttpClient.toRetrofit(): Retrofit = Retrofit.Builder()
    .baseUrl(BASE_URL)
    .client(this)
    .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
    .build()