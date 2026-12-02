package com.aedev.treep.passenger

import android.app.Application
import com.aedev.treep.core.common.TreepEnvironment
import com.aedev.treep.core.firebase.FirebaseBootstrapper
import com.aedev.treep.core.firebase.FirebaseEnvironment
import com.aedev.treep.core.identity.session.IdentityAppMode
import com.aedev.treep.passenger.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import javax.inject.Named

@HiltAndroidApp
class PassengerApplication : Application() {
    @Inject
    lateinit var firebaseBootstrapper: FirebaseBootstrapper

    override fun onCreate() {
        super.onCreate()
        firebaseBootstrapper.initialize(this)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object PassengerEnvironmentModule {
    @Provides
    @Singleton
    @Named("treep.identity.mode")
    fun provideIdentityAppMode(): IdentityAppMode = IdentityAppMode.PASSENGER

    @Provides
    @Singleton
    fun provideFirebaseEnvironment(): FirebaseEnvironment = FirebaseEnvironment(
        environment = TreepEnvironment.valueOf(BuildConfig.TREEP_ENVIRONMENT),
        projectId = BuildConfig.FIREBASE_PROJECT_ID,
        apiKey = BuildConfig.FIREBASE_API_KEY,
        applicationId = BuildConfig.FIREBASE_APPLICATION_ID,
        storageBucket = BuildConfig.FIREBASE_STORAGE_BUCKET,
        useEmulators = BuildConfig.FIREBASE_USE_EMULATORS,
        emulatorHost = BuildConfig.FIREBASE_EMULATOR_HOST,
    )

    @Provides
    @Singleton
    fun provideFirebaseBootstrapper(environment: FirebaseEnvironment): FirebaseBootstrapper =
        FirebaseBootstrapper(environment, BuildConfig.DEBUG && BuildConfig.FIREBASE_DEBUG_APP_CHECK)
}
