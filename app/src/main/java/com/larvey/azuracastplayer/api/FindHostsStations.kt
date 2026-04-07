package com.larvey.azuracastplayer.api

import android.util.Log
import androidx.compose.runtime.MutableState
import com.larvey.azuracastplayer.classes.data.StationJSON
import okhttp3.Credentials
import okhttp3.OkHttpClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface RetroFitPlaying {
  @GET("/api/nowplaying")
  fun getNowPlaying(): Call<List<StationJSON>>
}

fun findHostsStations(
  stationData: MutableMap<String, List<StationJSON>>,
  url: String,
  isSearchInvalid: MutableState<Boolean>,
  isAuthRequired: MutableState<Boolean>,
  username: String = "",
  password: String = ""
) {
  val okHttpClientBuilder = OkHttpClient.Builder()
  if (username.isNotEmpty()) {
    okHttpClientBuilder.addInterceptor { chain ->
      val request = chain.request().newBuilder()
        .header("Authorization", Credentials.basic(username, password))
        .build()
      chain.proceed(request)
    }
  }
  val retroFit = Retrofit.Builder()
    .baseUrl("https://$url")
    .client(okHttpClientBuilder.build())
    .addConverterFactory(GsonConverterFactory.create())
    .build()

  val retroFitAPI = retroFit.create(RetroFitPlaying::class.java)

  val nowPlayingCall: Call<List<StationJSON>> = retroFitAPI.getNowPlaying()

  nowPlayingCall!!.enqueue(object : Callback<List<StationJSON>?> {
    override fun onResponse(
      call: Call<List<StationJSON>?>,
      response: Response<List<StationJSON>?>
    ) {
      if (response.isSuccessful) {
        isAuthRequired.value = false
        val nowPlayingData: List<StationJSON> = response.body() ?: return
        if (nowPlayingData.isEmpty()) return

        stationData[url] = nowPlayingData
      } else {
        stationData.clear()
        isAuthRequired.value = response.code() == 401 || response.code() == 403
        isSearchInvalid.value = !isAuthRequired.value
      }
    }

    override fun onFailure(
      call: Call<List<StationJSON>?>,
      t: Throwable
    ) {
      Log.d(
        "DEBUG",
        t.toString()
      )
      isAuthRequired.value = false
      isSearchInvalid.value = true
      stationData.clear()
      return
    }
  })

}