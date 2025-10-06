package com.cibertec.exament1joyoorellana.model

data class Libro(
    val tituloLibro: String,
    val cantidadLibro: Int,
    val precioLibro: Double,
    val categoriaLibro: String
    )
        {
            val subtotal: Double
                get() = precioLibro * cantidadLibro
        }