package com.cibertec.exament1joyoorellana.ui.theme.screen


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cibertec.exament1joyoorellana.model.Libro
import com.cibertec.exament1joyoorellana.viewmodel.ViewModelLibro
import kotlinx.coroutines.launch
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.TopAppBarDefaults
import kotlin.math.roundToInt



@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun Screen(vm: ViewModelLibro = viewModel()) {

    val tituloDinamico = remember { mutableStateOf("") }
    val cantidadDinamico = remember { mutableStateOf(0) }
    val precioDinamico = remember { mutableStateOf(0.0) }
    val categorias = listOf("Fabula","Literatura","Poesía","Suspenso")
    var categoriaSeleccionado by remember { mutableStateOf(categorias[0]) }

    val notificacionSnack = remember { SnackbarHostState() }
    // corutina para mostrar notificaciones
    val corutina = rememberCoroutineScope()

    // Dialogos de alerta
    var showMissingFieldDialog by remember { mutableStateOf<Pair<Boolean, String>>(false to "") }
    var showConfirmClearDialog by remember { mutableStateOf(false) }
    var libroAEliminar by remember { mutableStateOf<Libro?>(null) }
    var showConfirmDeleteDialog by remember { mutableStateOf(false) }
    var lastSnackbarColor by remember { mutableStateOf(Color.Gray) }

    // --- DIÁLOGOS DE LA APLICACIÓN ---
    if (showMissingFieldDialog.first) {
        AlertDialog(
            onDismissRequest = { showMissingFieldDialog = false to "" },
            title = { Text("Error de Validación") },
            text = { Text(showMissingFieldDialog.second) },
            confirmButton = {
                Button(onClick = { showMissingFieldDialog = false to "" }) { Text("Aceptar") }
            }
        )
    }

    if (showConfirmClearDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmClearDialog = false },
            title = { Text("Limpiar Carrito") },
            text = { Text("¿Estás seguro de que deseas eliminar todos los libros del carrito?") },
            confirmButton = {
                Button(
                    onClick = {
                        vm.limpiarLibros()
                        showConfirmClearDialog = false
                        lastSnackbarColor = Color(0xFFEF9A9A)
                        corutina.launch { notificacionSnack.showSnackbar("Carrito limpiado con éxito.") }
                    }
                ) { Text("Sí, Limpiar") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showConfirmClearDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showConfirmDeleteDialog && libroAEliminar != null) {
        AlertDialog(
            onDismissRequest = {
                showConfirmDeleteDialog = false
                libroAEliminar = null
            },
            title = { Text("Eliminar Libro") },
            text = { Text("¿Seguro que quieres eliminar el libro \"${libroAEliminar?.tituloLibro}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        libroAEliminar?.let { vm.removeLibro(it) }
                        showConfirmDeleteDialog = false
                        libroAEliminar = null
                        lastSnackbarColor = Color(0xFFEF9A9A) // Light Red
                        corutina.launch { notificacionSnack.showSnackbar("Libro eliminado con éxito.") }
                    }
                ) { Text("Eliminar") }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showConfirmDeleteDialog = false
                        libroAEliminar = null
                    }
                ) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "LibroMundo - Carrito de Compras",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
        ,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    val resumen = buildString {
                        append("Subtotal: S/. ${String.format("%.2f", vm.subtotal.value)}\n")
                        append(
                            "Descuento (${(vm.porcentaje.value * 100).toInt()}%): S/. ${
                                String.format(
                                    "%.2f",
                                    vm.descuento.value
                                )
                            }\n"
                        )
                        append("Total: S/. ${String.format("%.2f", vm.total.value)}\n\n")
                        append("Libros en el carrito:\n")
                        vm.listaLibros.forEach { libro ->
                            val libroSubtotal = libro.precioLibro * libro.cantidadLibro
                            append("- ${libro.tituloLibro} (x${libro.cantidadLibro}) = S/. ${String.format("%.2f", libroSubtotal)}\n")
                        }
                    }

                    corutina.launch {
                        notificacionSnack.showSnackbar(
                            message = resumen,
                            duration = SnackbarDuration.Long
                        )
                    }
                },
                icon = { Icon(Icons.Default.Check, contentDescription = null) },
                text = { Text("Mostrar Resumen") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                expanded = vm.mostrarResumenLibros.value
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = notificacionSnack) { data ->
                Snackbar(
                    containerColor = lastSnackbarColor,
                    content = { Text(data.visuals.message) }
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            //  Título de sección
            Text(
                "Agregar Libro",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            //  Campos de texto
            OutlinedTextField(
                value = tituloDinamico.value,
                onValueChange = { tituloDinamico.value = it },
                label = { Text("Título del Libro") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = if (precioDinamico.value == 0.0) "" else precioDinamico.value.toString(),
                onValueChange = { newValue -> precioDinamico.value = newValue.toDoubleOrNull() ?: 0.0 },
                label = { Text("Precio Unitario") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = if (cantidadDinamico.value == 0) "" else cantidadDinamico.value.toString(),
                onValueChange = { newValue -> cantidadDinamico.value = newValue.toIntOrNull() ?: 0 },
                label = { Text("Cantidad") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(8.dp)
            )

            //  Dropdown (Categoría)
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it },
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                OutlinedTextField(
                    value = categoriaSeleccionado,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor() // Importante para anclar el menú
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    categorias.forEach { categoria ->
                        DropdownMenuItem(
                            text = { Text(categoria) },
                            onClick = {
                                categoriaSeleccionado = categoria
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 🔹 Botones principales
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Button(
                    onClick = {
                        // Validaciones básicas
                        if (tituloDinamico.value.isBlank() || precioDinamico.value <= 0.0 || cantidadDinamico.value <= 0) {
                            showMissingFieldDialog = true to "Completa todos los campos"
                            return@Button
                        }
                        val nuevoLibro = Libro(
                            tituloLibro = tituloDinamico.value,
                            precioLibro = precioDinamico.value,
                            cantidadLibro = cantidadDinamico.value,
                            categoriaLibro = categoriaSeleccionado
                        )
                        vm.addLibro(nuevoLibro)
                        tituloDinamico.value = ""
                        precioDinamico.value = 0.0
                        cantidadDinamico.value = 0
                        lastSnackbarColor = Color(0xFF1E8422) // Verde Oscuro
                        corutina.launch {
                            notificacionSnack.showSnackbar("Libro agregado con éxito")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Agregar Libro")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            //  Lista de libros
            Text(
                "Libros en el Carrito",
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(bottom = 8.dp)
            )

            if (vm.listaLibros.isEmpty()) {
                Text("No hay libros en el carrito", color = Color.Gray)
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(
                        items = vm.listaLibros,
                        key = { libro -> libro.hashCode() } 
                    ) { libro ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(libro.tituloLibro, fontWeight = FontWeight.Medium)
                                    Text(
                                        "Precio: S/. ${libro.precioLibro}  Cantidad: ${libro.cantidadLibro}",
                                        fontSize = 13.sp,
                                        color = Color.Gray
                                    )
                                }
                                IconButton(onClick = { 
                                    libroAEliminar = libro
                                    showConfirmDeleteDialog = true
                                 }) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            //  Totales
            Text("Subtotal: S/. ${String.format("%.2f", vm.subtotal.value)}")
            Text("Descuento: S/. ${String.format("%.2f", vm.descuento.value)} (${(vm.porcentaje.value * 100).toInt()}%)")
            Text("Total: S/. ${String.format("%.2f", vm.total.value)}", fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(8.dp))

            Row (
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ){
                OutlinedButton(
                    onClick = { showConfirmClearDialog = true },
                    modifier = Modifier
                        .weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Limpiar")
                }
                Button(
                    onClick = {
                        if (vm.listaLibros.isEmpty()) {
                            showMissingFieldDialog = true to "Debe haber al menos 1 libro en el carrito"
                            return@Button
                        }
                        vm.calculosTotales()
                        vm.mostrarResumenLibros.value = true

                        val pct = vm.porcentaje.value
                        val ahorro = vm.descuento.value

                        when ((pct * 100).roundToInt()) {
                            0 -> {
                                lastSnackbarColor = Color.Gray
                                corutina.launch {
                                    notificacionSnack.showSnackbar("No hay descuento aplicado")
                                }
                            }
                            10 -> {
                                lastSnackbarColor = Color(0xFF1E8422) // Verde
                                corutina.launch {
                                    notificacionSnack.showSnackbar("¡Genial! Ahorraste S/. ${String.format("%.2f", ahorro)}")
                                }
                            }
                            15 -> {
                                lastSnackbarColor = Color(0xFF1B639A) // Azul
                                corutina.launch {
                                    notificacionSnack.showSnackbar("¡Excelente! Ahorraste S/. ${String.format("%.2f", ahorro)}")
                                }
                            }
                            else -> { // 20%
                                lastSnackbarColor = Color(0xFFB18C3D) // Dorado
                                corutina.launch {
                                    notificacionSnack.showSnackbar("¡Increíble! Ahorraste S/. ${String.format("%.2f", ahorro)}")
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Calcular Total")
                }
            }
        }

    }
}
