package cl.nbsm.oursour.view

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val chile = Locale.forLanguageTag("es-CL")

// 6990 -> "$6.990"
fun formatearPrecio(valor: Int): String = "$" + String.format(chile, "%,d", valor)

// milisegundos -> "25-10-2026 14:30"
fun formatearFecha(milisegundos: Long): String =
    SimpleDateFormat("dd-MM-yyyy HH:mm", chile).format(Date(milisegundos))
