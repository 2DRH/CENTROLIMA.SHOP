package com.example.buscadorupn

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.buscadorupn.model.ItemBusqueda
import com.example.buscadorupn.ui.theme.BuscadorUPNTheme
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class BuscadorActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Leer el nombre del usuario (lo que ya tenías)
        val nombreUsuario = intent.getStringExtra("USER_NAME") ?: "Usuario"

        // 2. LEER EL MODO OSCURO DE SHAREDPREFERENCES
        val prefs = getSharedPreferences("ConfiguracionApp", Context.MODE_PRIVATE)
        val modoOscuroGuardado = prefs.getBoolean("pref_oscuro", false)

        setContent {
            val nombreUsuario = intent.getStringExtra("USER_NAME") ?: "Usuario"
            var categoriaSeleccionada by remember { mutableStateOf<String?>(null) }
            // La lista ahora vive aquí para que ambas pantallas la vean
            val listaItems = remember { mutableStateListOf<ItemBusqueda>() }

            BuscadorUPNTheme (darkTheme = modoOscuroGuardado) {
                if (categoriaSeleccionada == null) {
                    PantallaCategorias(
                        nombreUsuario = nombreUsuario,
                        onCategoriaSelected = { categoriaSeleccionada = it },
                        onLogout = { finish() },
                        listaItems = listaItems // Se la pasamos
                    )
                } else {
                    PantallaBuscador(
                        nombreUsuario = nombreUsuario,
                        categoriaFiltro = categoriaSeleccionada!!,
                        onBack = { categoriaSeleccionada = null },
                        onLogout = { finish() },
                        listaItems = listaItems // Se la pasamos
                    )
                }
            }
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCategorias(nombreUsuario: String, onCategoriaSelected: (String) -> Unit, onLogout: () -> Unit, listaItems: SnapshotStateList<ItemBusqueda> // Pasamos la lista para actualizarla al agregar
) {
    var mostrarDialogo by remember { mutableStateOf(false) }
    val esAdmin = nombreUsuario.contains("Diego", ignoreCase = true)
    val totalProductos = listaItems.size
    val categoriasCount = listaItems.groupBy { it.categoria }.mapValues { it.value.size }
    val categoriaMasPopular = categoriasCount.maxByOrNull { it.value }?.key ?: "N/A"
    val categorias = listOf(
        "Restaurantes" to Icons.Default.Restaurant,
        "Electrónica" to Icons.Default.Devices,
        "Farmacia" to Icons.Default.MedicalServices,
        "Petshop" to Icons.Default.Pets,
        "Supermercado" to Icons.Default.ShoppingCart
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "CENTROLIMA.shop", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        Text(text = "Hola, $nombreUsuario", style = MaterialTheme.typography.bodySmall)
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar Sesión")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        },
        // --- EL BOTÓN DE AGREGAR AHORA ESTÁ AQUÍ ---
        floatingActionButton = {
            if (nombreUsuario.contains("Diego", ignoreCase = true)) {
                FloatingActionButton(
                    onClick = { mostrarDialogo = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar Producto", tint = Color.White)
                }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {
            if (esAdmin) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Panel de Control", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Productos Sincronizados:", style = MaterialTheme.typography.bodySmall)
                            Text(text = "$totalProductos", fontWeight = FontWeight.ExtraBold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Categoría con más items:", style = MaterialTheme.typography.bodySmall)
                            Text(text = categoriaMasPopular, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Text("Categorías", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(20.dp))
            Text("Selecciona una para filtrar productos", modifier = Modifier.padding(bottom = 20.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(categorias) { (nombre, icono) ->
                    Card(
                        modifier = Modifier.fillMaxWidth().height(140.dp).clickable { onCategoriaSelected(nombre) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                            Icon(icono, contentDescription = null, modifier = Modifier.size(40.dp))
                            Text(text = nombre, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogo) {
        FormularioNuevoItem(
            onDismiss = { mostrarDialogo = false },
            onAgregar = { nuevoItem ->
                mostrarDialogo = false
                RetrofitClient.instancia.guardarProducto(nuevoItem).enqueue(object : Callback<ItemBusqueda> {
                    override fun onResponse(call: Call<ItemBusqueda>, response: Response<ItemBusqueda>) {
                        if (response.isSuccessful) {
                            response.body()?.let {
                                listaItems.add(it)
                            }
                        }
                    }

                    // CORRECCIÓN AQUÍ: El tipo debe ser Call<ItemBusqueda>, no ResponseBody
                    override fun onFailure(call: Call<ItemBusqueda>, t: Throwable) {
                        Log.e("ERROR", "Fallo al guardar: ${t.message}")
                    }
                })
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaBuscador(nombreUsuario: String, categoriaFiltro: String, onBack: () -> Unit, onLogout: () -> Unit, listaItems: SnapshotStateList<ItemBusqueda>) {
    var textoDigitado by remember { mutableStateOf("") }
    var mostrarDialogo by remember { mutableStateOf(false) }
    var mostrarMenu by remember { mutableStateOf(false) }
    val listaItems = remember { mutableStateListOf<ItemBusqueda>() }
    val context = LocalContext.current
    val dbHelper = remember { DatabaseHelper(context) }
    var itemAEditar by remember { mutableStateOf<ItemBusqueda?>(null) }

    LaunchedEffect(Unit) {
        RetrofitClient.instancia.obtenerProductos().enqueue(object : Callback<List<ItemBusqueda>> {
            override fun onResponse(call: Call<List<ItemBusqueda>>, response: Response<List<ItemBusqueda>>) {
                if (response.isSuccessful) {
                    response.body()?.let { productos ->
                        listaItems.clear()
                        listaItems.addAll(productos)
                        productos.forEach { dbHelper.insertarProductoLocal(it) }
                    }
                }
            }
            override fun onFailure(call: Call<List<ItemBusqueda>>, t: Throwable) {
                val productosLocales = dbHelper.listarProductosLocales()
                if (productosLocales.isNotEmpty()) {
                    listaItems.clear()
                    listaItems.addAll(productosLocales)
                }
            }
        })
    }

    // FILTRO DOBLE: Por categoría seleccionada Y por texto de búsqueda
    val resultadosFiltrados = listaItems.filter {
        it.categoria.equals(categoriaFiltro, ignoreCase = true) &&
                (it.nombre.contains(textoDigitado, ignoreCase = true) || it.establecimiento.contains(textoDigitado, ignoreCase = true))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = categoriaFiltro, style = MaterialTheme.typography.titleLarge)
                        Text(text = "Usuario: $nombreUsuario", style = MaterialTheme.typography.bodySmall)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { mostrarMenu = true }) {
                        Icon(imageVector = Icons.Default.MoreVert, contentDescription = null)
                    }
                    DropdownMenu(expanded = mostrarMenu, onDismissRequest = { mostrarMenu = false }) {
                        DropdownMenuItem(text = { Text("Cerrar Sesión") }, onClick = { mostrarMenu = false; onLogout() })
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        },
        ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            OutlinedTextField(
                value = textoDigitado,
                onValueChange = { textoDigitado = it },
                label = { Text("Buscar en $categoriaFiltro...") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(resultadosFiltrados) { item ->
                    CardResultado(
                        item = item,
                        esAdmin = nombreUsuario.contains("Diego", ignoreCase = true),
                        onEliminar = {
                            RetrofitClient.instancia.eliminarProducto(item.id).enqueue(object : Callback<ResponseBody> {
                                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                                    if (response.isSuccessful) listaItems.remove(item)
                                }
                                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                                    Log.e("ERROR", t.message.toString())
                                }
                            })
                        },
                        onEditar = {
                            itemAEditar = item     // Guardamos el item que queremos cambiar
                            mostrarDialogo = true  // Abrimos el formulario
                        },
                        onClick = {
                            if (item.latitud != 0.0 && item.longitud != 0.0) {
                                val gmmIntentUri = Uri.parse("geo:${item.latitud},${item.longitud}?q=${Uri.encode(item.establecimiento)}")
                                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                                    setPackage("com.google.android.apps.maps")
                                }
                                try { context.startActivity(mapIntent) }
                                catch (e: Exception) {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${item.latitud},${item.longitud}")))
                                }
                            } else {
                                Toast.makeText(context, "Sin ubicación", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }
    }

    if (mostrarDialogo) {
        FormularioNuevoItem(
            itemParaEditar = itemAEditar, // Si es null, crea. Si tiene datos, edita.
            onDismiss = {
                mostrarDialogo = false
                itemAEditar = null // Limpiar después de cerrar
            },
            onAgregar = { productoModificado ->
                mostrarDialogo = false

                if (itemAEditar == null) {
                    // --- LÓGICA DE CREAR (POST) ---
                    RetrofitClient.instancia.guardarProducto(productoModificado).enqueue(object : Callback<ItemBusqueda> {
                        override fun onResponse(call: Call<ItemBusqueda>, response: Response<ItemBusqueda>) {
                            if (response.isSuccessful) response.body()?.let { listaItems.add(it) }
                        }
                        override fun onFailure(call: Call<ItemBusqueda>, t: Throwable) { /* Error */ }
                    })
                } else {
                    // --- LÓGICA DE ACTUALIZAR (PUT) ---
                    RetrofitClient.instancia.actualizarProducto(productoModificado.id, productoModificado).enqueue(object : Callback<ResponseBody> {
                        override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                            println("DEBUG: Código de respuesta: ${response.code()}") // <-- AGREGA ESTO
                            if (response.isSuccessful) {
                                // BUSCAMOS EL PRODUCTO EN LA LISTA Y LO REEMPLAZAMOS
                                val index = listaItems.indexOfFirst { it.id == productoModificado.id }
                                if (index != -1) {
                                    listaItems[index] = productoModificado // Esto refresca la pantalla
                                }
                                itemAEditar = null // Muy importante para resetear el formulario
                            } else {
                                // Imprime esto en el Logcat para ver si el servidor te rechaza (Error 400, 500, etc)
                                println("DEBUG: Error del servidor: ${response.errorBody()?.string()}")
                                //---->>> Log.e("DEBUG", "Error del servidor: ${response.code()}")
                            }
                        }
                        override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                            println("DEBUG: FALLO TOTAL: ${t.message}") // <-- SI NO HAY INTERNET, SALDRÁ AQUÍ
                            // ---> Log.e("API", "Error al actualizar")
                        }
                    })
                }
            }
        )
    }
}

@Composable
fun CardResultado(item: ItemBusqueda, esAdmin: Boolean, onEliminar: () -> Unit, onEditar: () -> Unit, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(4.dp).clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = item.urlImagen,
                contentDescription = null,
                modifier = Modifier.size(70.dp).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
                error = painterResource(id = android.R.drawable.ic_menu_report_image)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = item.establecimiento, style = MaterialTheme.typography.bodySmall)
            }
            if (esAdmin) {
                Row {
                    IconButton(onClick = onEditar) { // BOTÓN EDITAR
                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color(0xFFFFA500)) // Color Naranja
                    }
                    IconButton(onClick = onEliminar) { // BOTÓN ELIMINAR
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioNuevoItem(itemParaEditar: ItemBusqueda? = null, onDismiss: () -> Unit, onAgregar: (ItemBusqueda) -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("Restaurantes") } // Valor inicial por defecto
    var establecimiento by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var urlImagen by remember { mutableStateOf("") }
    var latitud by remember { mutableStateOf("") }
    var longitud by remember { mutableStateOf("") }

    // Estados para el menú desplegable
    val opcionesCategorias = listOf("Restaurantes", "Electrónica", "Farmacia", "Petshop", "Supermercado")
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (itemParaEditar == null) "Agregar Nuevo Producto" else "Editar Producto",
            fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre del Producto") }, modifier = Modifier.fillMaxWidth())

                // --- MENÚ DESPLEGABLE PARA CATEGORÍAS ---
                ExposedDropdownMenuBox(expanded = expanded,onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = categoria,
                        onValueChange = {},
                        readOnly = true, // Evita que el usuario escriba texto manual
                        label = { Text("Categoría") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        opcionesCategorias.forEach { opcion ->
                            DropdownMenuItem(
                                text = { Text(opcion) },
                                onClick = {
                                    categoria = opcion
                                    expanded = false
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                            )
                        }
                    }
                }
                // ------------------------------------------

                OutlinedTextField(value = establecimiento, onValueChange = { establecimiento = it }, label = { Text("Tienda/Establecimiento") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = urlImagen, onValueChange = { urlImagen = it }, label = { Text("URL Imagen (.jpg/.png)") }, modifier = Modifier.fillMaxWidth())

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = latitud,
                        onValueChange = { latitud = it },
                        label = { Text("Latitud") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = longitud,
                        onValueChange = { longitud = it },
                        label = { Text("Longitud") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    println("DEBUG: Click en el botón GUARDAR/ACTUALIZAR") // Esto debe salir en Logcat
                    onAgregar(ItemBusqueda(
                        id = itemParaEditar?.id ?: 0, // Mantenemos el ID si estamos editando
                        nombre = nombre,
                        categoria = categoria,
                        establecimiento = establecimiento,
                        descripcion = descripcion,
                        urlImagen = urlImagen,
                        latitud = latitud.toDoubleOrNull() ?: 0.0,
                        longitud = longitud.toDoubleOrNull() ?: 0.0
                    ))
                },
                enabled = nombre.isNotBlank() && establecimiento.isNotBlank()
            ) {
                Text(if (itemParaEditar == null) "Guardar" else "Actualizar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}