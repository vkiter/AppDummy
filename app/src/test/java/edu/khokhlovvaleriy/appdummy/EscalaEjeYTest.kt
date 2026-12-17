package edu.khokhlovvaleriy.appdummy

import edu.khokhlovvaleriy.appdummy.utils.EscalaEjeY
import edu.khokhlovvaleriy.appdummy.utils.calcularEscalaEjeY
import org.junit.Assert.assertEquals
import org.junit.Test

class EscalaEjeYTest {

    @Test
    fun `sin datos la escala es minima`() {
        assertEquals(EscalaEjeY(maximo = 1, paso = 1), calcularEscalaEjeY(0))
    }

    @Test
    fun `con valores pequenos el paso es 1`() {
        assertEquals(EscalaEjeY(maximo = 3, paso = 1), calcularEscalaEjeY(3))
    }

    @Test
    fun `el maximo del eje nunca queda por debajo del dato mayor`() {
        assertEquals(EscalaEjeY(maximo = 12, paso = 3), calcularEscalaEjeY(10))
    }

    @Test
    fun `si el dato cae justo en una division no sobra espacio`() {
        assertEquals(EscalaEjeY(maximo = 8, paso = 2), calcularEscalaEjeY(8))
    }
}