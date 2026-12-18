
package com.example.shalatku.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class Reminder(
    val userId: Int,
    val id: Int,
    val title: String,
    val completed: Boolean
)

interface ReminderApiService {
    @GET("todos")
    suspend fun getReminders(): List<Reminder>

    @GET("todos/{id}")
    suspend fun getReminder(@Path("id") id: Int): Reminder
}

object RetrofitClient {
    val api: ReminderApiService = Retrofit.Builder()
        .baseUrl("https://jsonplaceholder.typicode.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ReminderApiService::class.java)
}
