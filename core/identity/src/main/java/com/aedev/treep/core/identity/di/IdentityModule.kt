package com.aedev.treep.core.identity.di

import com.aedev.treep.core.identity.auth.IdentityAuthRepository
import com.aedev.treep.core.identity.auth.UnavailableIdentityAuthRepository
import com.aedev.treep.core.identity.data.FirebaseIdentityProfileRepository
import com.aedev.treep.core.identity.data.IdentityProfileRepository
import com.aedev.treep.core.identity.data.UnavailableIdentityProfileRepository
import com.aedev.treep.core.firebase.FirebaseEnvironment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object IdentityBindingsModule {
    @Provides
    @Singleton
    fun bindAuthRepository(environment: FirebaseEnvironment, auth: Provider<FirebaseAuth>): IdentityAuthRepository =
        if (environment.isConfigured) com.aedev.treep.core.identity.auth.FirebaseIdentityAuthRepository(auth.get())
        else UnavailableIdentityAuthRepository()

    @Provides
    @Singleton
    fun bindProfileRepository(
        environment: FirebaseEnvironment,
        firestore: Provider<FirebaseFirestore>,
        functions: Provider<FirebaseFunctions>,
        storage: Provider<FirebaseStorage>,
        @dagger.hilt.android.qualifiers.ApplicationContext context: android.content.Context,
    ): IdentityProfileRepository = if (environment.isConfigured) {
        FirebaseIdentityProfileRepository(firestore.get(), functions.get(), storage.get(), context)
    } else {
        UnavailableIdentityProfileRepository()
    }
}

@Module
@InstallIn(SingletonComponent::class)
object FirebaseIdentityModule {
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFunctions(): FirebaseFunctions = FirebaseFunctions.getInstance("asia-southeast1")

    @Provides
    @Singleton
    fun provideStorage(): FirebaseStorage = FirebaseStorage.getInstance()
}
