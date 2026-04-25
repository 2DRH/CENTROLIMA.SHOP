package com.example.buscadorupn

import okhttp3.ResponseBody
import com.example.buscadorupn.model.ItemBusqueda
import retrofit2.Call
import retrofit2.http.DELETE
import retrofit2.http.Path
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface ProductoService {
    @GET("api/productos")
    fun obtenerProductos(): Call<List<ItemBusqueda>>

    // NUEVO: Método para enviar datos al servidor
    @POST("api/productos")
    fun guardarProducto(@Body producto: ItemBusqueda): Call<ItemBusqueda>

    @DELETE("api/productos/{id}")
    fun eliminarProducto(@Path("id") id: Int): Call<ResponseBody>

    @PUT("api/productos/{id}")
    fun actualizarProducto(@Path("id") id: Int, @Body productoActualizado: ItemBusqueda): Call<ResponseBody>
}