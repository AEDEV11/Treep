package com.aedev.treep.partner

import android.app.Application
import android.content.Context
import com.aedev.treep.core.common.TreepEnvironment
import com.aedev.treep.core.firebase.FirebaseBootstrapper
import com.aedev.treep.core.firebase.FirebaseEnvironment
import com.aedev.treep.core.identity.session.IdentityAppMode
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@HiltAndroidApp
class PartnerApplication : Application() {
    @Inject
    lateinit var firebaseBootstrapper: FirebaseBootstrapper

    override fun onCreate() {
        super.onCreate()
        firebaseBootstrapper.initialize(this)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object PartnerEnvironmentModule {
    @Provides
    @Singleton
    @Named("treep.identity.mode")
    fun provideIdentityAppMode(): IdentityAppMode = IdentityAppMode.PARTNER

    @Provides
    @Singleton
    fun provideFirebaseEnvironment(@ApplicationContext context: Context): FirebaseEnvironment =
        FirebaseEnvironment.fromDefaultApp(context, TreepEnvironment.valueOf(BuildConfig.TREEP_ENVIRONMENT))

    @Provides
    @Singleton
    fun provideFirebaseBootstrapper(environment: FirebaseEnvironment): FirebaseBootstrapper =
        FirebaseBootstrapper(environment)
}
