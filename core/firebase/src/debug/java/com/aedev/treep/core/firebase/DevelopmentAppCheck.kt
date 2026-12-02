package com.aedev.treep.core.firebase

import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

internal fun developmentAppCheckFactory(): AppCheckProviderFactory =
    DebugAppCheckProviderFactory.getInstance()
