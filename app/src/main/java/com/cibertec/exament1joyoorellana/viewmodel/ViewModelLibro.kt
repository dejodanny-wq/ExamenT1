package com.cibertec.exament1joyoorellana.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.cibertec.exament1joyoorellana.model.Libro

class ViewModelLibro : ViewModel(){

    val subtotal = mutableStateOf(0.0)
    val descuento = mutableStateOf(0.0)
    val porcentaje = mutableStateOf(0.0)
    val total = mutableStateOf(0.0)

    val mostrarResumenLibros = mutableStateOf(false)
    val listaLibros = mutableStateListOf<Libro>()

    // FUNCIONES PARA CALCULAR PORCENTAJE Y TOTALES
    private fun calcularPorcentaje(totalLibros: Int): Double {
        return when {
            totalLibros in 3..5 -> 0.10
            totalLibros in 6..10 -> 0.15
            totalLibros > 10 -> 0.20
            else -> 0.0
        }
    }

    fun calculosTotales() {
        val totalDeLibros = listaLibros.sumOf { it.cantidadLibro }
        subtotal.value = listaLibros.sumOf { it.subtotal }
        val pctDescuento = calcularPorcentaje(totalDeLibros)
        descuento.value = subtotal.value * pctDescuento
        porcentaje.value = pctDescuento
        total.value = subtotal.value - descuento.value
    }

    // FUNCIONES CRUD LIBROS

    fun addLibro(libro: Libro){
        listaLibros.add(libro)
        calculosTotales()
    }

    fun removeLibro(libro: Libro){
        listaLibros.remove(libro)
        calculosTotales()
    }

    fun limpiarLibros(){
        listaLibros.clear()
        subtotal.value = 0.0
        descuento.value = 0.0
        porcentaje.value = 0.0
        total.value = 0.0
        mostrarResumenLibros.value = false
    }

}