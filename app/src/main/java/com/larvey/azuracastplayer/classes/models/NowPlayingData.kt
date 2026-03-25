package com.larvey.azuracastplayer.classes.models

import android.net.Uri
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.media3.common.Player
import com.larvey.azuracastplayer.api.fetchStationData
import com.larvey.azuracastplayer.api.refreshMetadata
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
      url = url,
      shortCode = shortCode,
      mountURI = nowPlayingMount.value,
      reset = reset == true,
      mediaPlayer = mediaPlayer,
      staticData = staticData,
      username = nowPlayingUsername.value,
      password = nowPlayingPassword.value
    )
  }

  fun setPlaybackSource(
    mountURI: Uri,
    url: String,
    shortCode: String,
    mediaPlayer: Player?,
    username: String = "",
    password: String = ""
  ) {
    mediaPlayer?.stop()
    nowPlayingUsername.value = username
    nowPlayingPassword.value = password
    val authMount = if (username.isNotEmpty()) {
      val encoded = "${Uri.encode(username)}:${Uri.encode(password)}@"
      mountURI.toString().fixHttps().replace("://", "://$encoded")
    } else {
      mountURI.toString().fixHttps()
    }
    nowPlayingMount.value = authMount
    nowPlayingURL.value = url
    nowPlayingShortCode.value = shortCode

    setMediaMetadata(
      url = url,
      shortCode = shortCode,
      mediaPlayer = mediaPlayer,
      reset = true
    )
  }

  fun getStationInformation(url: String, shortCode: String, username: String = "", password: String = "") {
    fetchStationData(
      staticDataMap = staticDataMap,
      url = url,
      shortCode = shortCode,
      username = username,
      password = password
    )
  }
}