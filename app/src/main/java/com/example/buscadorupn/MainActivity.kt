package com.example.buscadorupn

import android.content.Context
import com.example.buscadorupn.model.Usuario // Tu clase modelo
import okhttp3.ResponseBody // Para la respuesta del servidor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.buscadorupn.ui.theme.BuscadorUPNTheme
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.buscadorupn.model.UsuarioLogin
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import android.content.Intent
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.text.font.FontStyle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // 1. Obtenemos el contexto para el Intent de forma segura
            val contexto = androidx.compose.ui.platform.LocalContext.current

            var isDarkMode by remember { mutableStateOf(false) }

            BuscadorUPNTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Eliminamos la lógica de 'nombreUsuarioLogueado' aquí,
                    // ya que ahora usamos una Actividad separada (BuscadorActivity)

                    PantallaLogin(
                        isDarkMode = isDarkMode,
                        onThemeChange = { nuevoValor ->
                            isDarkMode = nuevoValor
                            // GUARDAR EN EL DISCO
                            val prefs = getSharedPreferences("ConfiguracionApp", Context.MODE_PRIVATE)
                            prefs.edit().putBoolean("pref_oscuro", nuevoValor).apply()
                        },
                        onLoginSuccess = { nombre ->
                            // USAMOS EL INTENT PARA CAMBIAR DE ACTIVIDAD (Requisito B)
                            val intent = Intent(contexto, BuscadorActivity::class.java).apply {
                                putExtra("USER_NAME", nombre)
                                // Opcional: pasar el modo oscuro a la siguiente actividad
                                putExtra("MODO_OSCURO", isDarkMode)
                            }
                            contexto.startActivity(intent)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PantallaLogin(isDarkMode: Boolean, onThemeChange: (Boolean) -> Unit, onLoginSuccess: (String) -> Unit) {
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var mostrarRegistro by remember { mutableStateOf(false) }

    if (mostrarRegistro) {
        FormularioRegistro(onDismiss = { mostrarRegistro = false })
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp), // Reducimos padding para que el switch no se vea muy adentro
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- PASO B: AGREGAR EL SWITCH AQUÍ ARRIBA ---
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Switch(
                checked = isDarkMode,
                onCheckedChange = { onThemeChange(it) }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isDarkMode) "Modo Oscuro" else "Modo Claro",
                style = MaterialTheme.typography.labelMedium
            )
        }

        // Espacio para empujar el resto del contenido al centro
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icono del Carrito o Candado
            Icon(
                imageVector = Icons.Default.ShoppingCart, // Cambiado a ShoppingCart por tu imagen de centrolima
                contentDescription = null,
                modifier = Modifier.size(100.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            // NOMBRE ACTUALIZADO: CENTROLIMA.shop
            Text(
                text = "CENTROLIMA.shop",
                style = MaterialTheme.typography.displaySmall, // Un poco más grande para destacar
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo (diego@upn.pe)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            if (mensajeError.isNotEmpty()) {
                Text(text = mensajeError, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (cargando) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = {
                        cargando = true
                        val datos = UsuarioLogin(correo, password)
                        RetrofitClient.instanciaAuth.login(datos).enqueue(object : retrofit2.Callback<okhttp3.ResponseBody> {
                            override fun onResponse(call: retrofit2.Call<okhttp3.ResponseBody>, response: retrofit2.Response<okhttp3.ResponseBody>) {
                                cargando = false
                                val respuestaRaw = response.body()?.string() ?: ""
                                if (respuestaRaw.startsWith("OK:")) {
                                    val nombreExtraido = respuestaRaw.substring(3)
                                    onLoginSuccess(nombreExtraido)
                                } else {
                                    mensajeError = "Correo o contraseña incorrectos"
                                }
                            }
                            override fun onFailure(call: retrofit2.Call<okhttp3.ResponseBody>, t: Throwable) {
                                cargando = false
                                mensajeError = "Error de red: ${t.message}"
                            }
                        })
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Entrar", fontWeight = FontWeight.Bold)
                }

                TextButton(onClick = { mostrarRegistro = true }) {
                    Text("¿No tienes cuenta? Regístrate aquí")
                }
            }
        }
    }
}

@Composable
fun FormularioRegistro(onDismiss: () -> Unit) {
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Crear Nueva Cuenta") },
        text = {
            Column {
                TextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre Completo") })
                Spacer(modifier = Modifier.height(8.dp))
                TextField(value = correo, onValueChange = { correo = it }, label = { Text("Correo Institucional") })
                Spacer(modifier = Modifier.height(8.dp))
                TextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña") },
                    visualTransformation = PasswordVisualTransformation())

                if(mensaje.isNotEmpty()) Text(mensaje, color = Color.Red)
            }
        },
        confirmButton = {
            Button(onClick = {
                val nuevo = Usuario(0, correo, password, nombre) // Asegúrate de tener este modelo
                RetrofitClient.instanciaAuth.registrar(nuevo).enqueue(object : Callback<ResponseBody> {
                    override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                        if (response.body()?.string()?.contains("OK") == true) {
                            onDismiss() // Cerramos al tener éxito
                        } else {
                            mensaje = "Error al registrar"
                        }
                    }
                    override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                        mensaje = "Fallo de red"
                    }
                })
            }) { Text("Registrar") }
        }
    )
}