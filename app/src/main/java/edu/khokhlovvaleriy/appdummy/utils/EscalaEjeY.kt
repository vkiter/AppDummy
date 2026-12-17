package edu.khokhlovvaleriy.appdummy.utils

import kotlin.math.ceil

data class EscalaEjeY(
    val maximo: Int,
    val paso: Int
)

fun calcularEscalaEjeY(valorMaximo: Int, divisiones: Int = 4): EscalaEjeY {
    if (valorMaximo <= 0) return EscalaEjeY(maximo = 1, paso = 1)
    val paso = ceil(valorMaximo.toDouble() / divisiones).toInt().coerceAtLeast(1)
    val maximo = ceil(valorMaximo.toDouble() / paso).toInt() * paso
    return EscalaEjeY(maximo = maximo, paso = paso)
}