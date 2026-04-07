package com.larvey.azuracastplayer.classes.models

import android.net.Uri
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.media3.common.Player
import com.larvey.azuracastplayer.api.fetchStationData
import com.larvey.azuracastplayer.api.refreshMetadata
import com.larvey.azuracastplayer.classes.data.StationCredentials
import com.larvey.azuracastplayer.classes.data.StationJSON
import com.larvey.azuracastplayer.utils.fixHttps

class NowPlayingData {

  val staticDataMap = mutableStateMapOf<Pair<String, String>, StationJSON>()

  val staticData = mutableStateOf<StationJSON?>(null)

  var nowPlayingURL = mutableStateOf("")
  var nowPlayingShortCode = mutableStateOf("")
  var nowPlayingMount = mutableStateOf("")
  var nowPlayingUsername = mutableStateOf("")
  var nowPlayingPassword = mutableStateOf("")

  fun setMediaMetadata(
    url: String, shortCode: String, mediaPlayer: Player?, reset: Boolean? = false
  ) {
    refreshMetadata(
      staticDataMap = staticDataMap,
      credentials = StationCredentials(url, shortCode, nowPlayingUsername.value, nowPlayingPassword.value),
      mountURI = nowPlayingMount.value,
      reset = reset == true,
      mediaPlayer = mediaPlayer,
      staticData = staticData,
    )
  }

  fun setPlaybackSource(
    mountURI: Uri,
    credentials: StationCredentials,
    mediaPlayer: Player?,
  ) {
    mediaPlayer?.stop()
    nowPlayingUsername.value = credentials.username
    nowPlayingPassword.value = credentials.password
    val authMount = if (credentials.username.isNotEmpty()) {
      val encoded = "${Uri.encode(credentials.username)}:${Uri.encode(credentials.password)}@"
      mountURI.toString().fixHttps().replace("://", "://$encoded")
    } else {
      mountURI.toString().fixHttps()
    }
    nowPlayingMount.value = authMount
    nowPlayingURL.value = credentials.url
    nowPlayingShortCode.value = credentials.shortCode

    setMediaMetadata(
      url = credentials.url,
      shortCode = credentials.shortCode,
      mediaPlayer = mediaPlayer,
      reset = true
    )
  }

  fun getStationInformation(credentials: StationCredentials) {
    fetchStationData(
      staticDataMap = staticDataMap,
      credentials = credentials
    )
  }
}