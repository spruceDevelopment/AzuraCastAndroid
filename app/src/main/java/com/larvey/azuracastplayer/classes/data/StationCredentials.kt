package com.larvey.azuracastplayer.classes.data

data class StationCredentials(
  val url: String,
  val shortCode: String,
  val username: String = "",
  val password: String = ""
)

fun SavedStation.toStationCredentials() = StationCredentials(
  url = url,
  shortCode = shortcode,
  username = username,
  password = password
)
