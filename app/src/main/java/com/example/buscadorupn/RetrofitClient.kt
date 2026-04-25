package com.example.buscadorupn

import com.example.buscadorupn.model.Usuario
import com.example.buscadorupn.model.UsuarioLogin // Asegúrate de tener este modelo
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

// --- 1. Definimos la interfaz del Login aquí mismo o en un archivo aparte ---
interface AuthApi {
    @POST("api/auth/login")
    fun login(@Body usuario: UsuarioLogin): Call<ResponseBody>

    @POST("api/auth/registrar") // <--- Nueva ruta para registrar
    fun registrar(@Body usuario: Usuario): Call<ResponseBody>
}

object RetrofitClient {
    private const val BASE_URL = "http://192.168.18.14:9090/"

    // Creamos una única instancia de Retrofit
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // --- 2. Servicio para los Productos (el que ya tenías) ---
    val instancia: ProductoService by lazy {
        retrofit.create(ProductoService::class.java)
    }

    // --- 3. NUEVO: Servicio para la Autenticación ---
    val instanciaAuth: AuthApi by lazy {
        retrofit.create(AuthApi::class.java)
    }
}