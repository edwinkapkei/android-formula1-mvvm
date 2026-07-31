package com.edwinkapkei.formula1.di

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.android.Android

actual fun httpClientEngine(): HttpClientEngineFactory<*> = Android
