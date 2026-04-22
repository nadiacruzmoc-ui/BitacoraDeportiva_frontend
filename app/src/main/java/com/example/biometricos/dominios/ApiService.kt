package com.example.biometricos.dominios

import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @GET("obtener")
    fun obtenerEntrenamientos(): Call<List<EntradaBitacora>>

    @POST("guardar")
    fun guardarEntrenamiento(@Body entrada: EntradaBitacora): Call<Void>

    @PUT("editar/{id}")
    fun editarEntrenamiento(
        @Path("id") id: String,
        @Body entrada: EntradaBitacora
    ): Call<Void>
}