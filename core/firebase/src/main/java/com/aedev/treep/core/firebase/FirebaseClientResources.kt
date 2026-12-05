package com.aedev.treep.core.firebase

import android.content.Context
import androidx.annotation.StringRes

/** Reads an app-owned OAuth client resource without depending on an app R class. */
object FirebaseClientResources {
    fun webClientId(context: Context, @StringRes resourceId: Int): String = context.getString(resourceId)
}
