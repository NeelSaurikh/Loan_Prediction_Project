package com.example.loanpredictionapp.data

object ApiConfig {
    /**
     * The only place the base URL lives.
     *  - Android emulator:       http://10.0.2.2:8000/
     *  - Real phone, same Wi-Fi: http://<laptop-ip>:8000/  (e.g. http://192.168.0.141:8000/)
     */
    const val BASE_URL = "http://10.42.0.1:8000/"

    const val TIMEOUT_SECONDS = 15L
}
