package edu.khokhlovvaleriy.appdummy

import edu.khokhlovvaleriy.appdummy.data.datasource.remote.dto.LibroDto
import edu.khokhlovvaleriy.appdummy.data.datasource.remote.dto.toLibro
import edu.khokhlovvaleriy.appdummy.data.datasource.remote.dto.toLibros
import edu.khokhlovvaleriy.appdummy.utils.Isbn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LibroMapperTest {

    @Test
    fun `un documento sin key se descarta`() {
        assertNull(LibroDto(key = null, title = "Sin id").toLibro())
    }

    @Test
    fun `se prefiere el ISBN de 13 digitos`() {
        val dto = LibroDto(
            key = "/works/OL1W",
            title = "Project Hail Mary",
            isbn = listOf("0593135202", "9780593135204")
        )
        assertEquals("9780593135204", dto.toLibro()?.isbn)
    }

    @Test
    fun `varios autores se unen con comas`() {
        val dto = LibroDto(
            key = "/works/OL2W",
            title = "Buenos presagios",
            authorName = listOf("Terry Pratchett", "Neil Gaiman")
        )
        assertEquals("Terry Pratchett, Neil Gaiman", dto.toLibro()?.autor)
    }

    @Test
    fun `toLibros descarta los documentos invalidos`() {
        val docs = listOf(
            LibroDto(key = "/works/OL3W", title = "Válido"),
            LibroDto(key = null, title = "Sin key"),
            LibroDto(key = "/works/OL4W", title = null)
        )
        assertEquals(1, docs.toLibros().size)
    }

    @Test
    fun `el digito de control del ISBN-13 se comprueba`() {
        assertTrue(Isbn.esValido13("978-0-593-13520-4"))
        assertFalse(Isbn.esValido13("9780593135205"))
    }
}