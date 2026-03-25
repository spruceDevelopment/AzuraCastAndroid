package com.larvey.azuracastplayer.session

import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.TransferListener

/**
 * A DataSource that intercepts URIs containing userinfo (user:pass@host) and injects
 * an Authorization: Basic header, then strips the credentials from the URI before
 * forwarding to the real DefaultHttpDataSource.
 *
 * ExoPlayer's DefaultHttpDataSource uses HttpURLConnection which does NOT automatically
 * handle user:pass@ in URLs for Basic Auth, so this wrapper is required.
 */
@UnstableApi
class AuthAwareDataSource(private val upstream: HttpDataSource) : HttpDataSource by upstream {

  override fun open(dataSpec: DataSpec): Long {
    val uri = dataSpec.uri
    val userInfo = uri.userInfo
    return if (!userInfo.isNullOrEmpty()) {
      val colonIdx = userInfo.indexOf(':')
      val user = Uri.decode(if (colonIdx >= 0) userInfo.substring(0, colonIdx) else userInfo)
      val pass = Uri.decode(if (colonIdx >= 0) userInfo.substring(colonIdx + 1) else "")
      val credentials = Base64.encodeToString(
        "$user:$pass".toByteArray(Charsets.UTF_8),
        Base64.NO_WRAP
      )
      upstream.setRequestProperty("Authorization", "Basic $credentials")
      Log.d("DEBUG-AUTH", "Injecting Basic Auth for host: ${uri.host}")
      val cleanUri = Uri.Builder()
        .scheme(uri.scheme)
        .encodedAuthority(
          (uri.host ?: "") + if (uri.port != -1) ":${uri.port}" else ""
        )
        .encodedPath(uri.encodedPath ?: "/")
        .encodedQuery(uri.encodedQuery)
        .fragment(uri.fragment)
        .build()
      upstream.open(dataSpec.buildUpon().setUri(cleanUri).build())
    } else {
      upstream.open(dataSpec)
    }
  }
}

@UnstableApi
class AuthAwareDataSourceFactory : DataSource.Factory {
  private val httpDataSourceFactory = DefaultHttpDataSource.Factory()

  override fun createDataSource(): DataSource =
    AuthAwareDataSource(httpDataSourceFactory.createDataSource())
}
