package com.aedev.treep.core.firebase

import com.google.firebase.appcheck.AppCheckProviderFactory

internal fun developmentAppCheckFactory(): AppCheckProviderFactory =
    error("The Firebase App Check debug provider is unavailable in release builds.")
