package com.elan.app.auth

import android.content.Context
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import com.elan.app.BuildConfig

object OAuth {
    fun configured() = BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    fun start(context: Context, provider: String) {
        require(provider == "google" || provider == "discord")
        require(configured()) { "Configure SUPABASE_URL et SUPABASE_ANON_KEY dans les secrets GitHub." }
        val base = BuildConfig.SUPABASE_URL.trimEnd('/')
        val url = Uri.parse("$base/auth/v1/authorize")
            .buildUpon()
            .appendQueryParameter("provider", provider)
            .appendQueryParameter("redirect_to", "elan://auth/callback")
            .appendQueryParameter("response_type", "token")
            .build()
        CustomTabsIntent.Builder().build().launchUrl(context, url)
    }

    fun tokenFrom(uri: Uri?): String? {
        val fragment = uri?.fragment ?: return null
        return fragment.split("&").firstOrNull { it.startsWith("access_token=") }
            ?.substringAfter("=")
    }
}
