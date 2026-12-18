package edu.khokhlovvaleriy.appdummy.screens.estadisticas

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import edu.khokhlovvaleriy.appdummy.data.model.ConteoGrupo
import edu.khokhlovvaleriy.appdummy.utils.calcularEscalaEjeY

@Composable
fun GraficoBarras(
    datos: List<ConteoGrupo>,
    modifier: Modifier = Modifier
) {
    val escala = remember(datos) { calcularEscalaEjeY(datos.maxOfOrNull { it.total } ?: 0) }

    val progreso = remember { Animatable(0f) }
    LaunchedEffect(datos) {
        progreso.snapTo(0f)
        progreso.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
        )
    }

    val medidorTexto = rememberTextMeasurer()
    val colorBarra = MaterialTheme.colorScheme.primary
    val colorEje = MaterialTheme.colorScheme.onSurfaceVariant
    val estiloTexto = MaterialTheme.typography.labelSmall.copy(
        color = MaterialTheme.colorScheme.onSurface
    )
    val descripcion = datos.joinToString { "${it.etiqueta}: ${it.total}" }

    Canvas(
        modifier = modifier.semantics {
            contentDescription = "Gráfico de barras. $descripcion"
        }
    ) {
        val margenIzquierdo = 36.dp.toPx()
        val margenInferior = 28.dp.toPx()
        val margenSuperior = 20.dp.toPx()
        val anchoGrafico = size.width - margenIzquierdo
        val altoGrafico = size.height - margenInferior - margenSuperior
        val origenY = margenSuperior + altoGrafico

        for (valor in 0..escala.maximo step escala.paso) {
            val y = origenY - altoGrafico * valor / escala.maximo
            drawLine(
                color = colorEje.copy(alpha = 0.25f),
                start = Offset(margenIzquierdo, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
            val texto = medidorTexto.measure(text = valor.toString(), style = estiloTexto)
            drawText(
                textLayoutResult = texto,
                topLeft = Offset(
                    x = margenIzquierdo - texto.size.width - 6.dp.toPx(),
                    y = y - texto.size.height / 2f
                )
            )
        }

        drawLine(
            color = colorEje,
            start = Offset(margenIzquierdo, margenSuperior),
            end = Offset(margenIzquierdo, origenY),
            strokeWidth = 2.dp.toPx()
        )
        drawLine(
            color = colorEje,
            start = Offset(margenIzquierdo, origenY),
            end = Offset(size.width, origenY),
            strokeWidth = 2.dp.toPx()
        )

        if (datos.isEmpty()) return@Canvas

        val anchoHueco = anchoGrafico / datos.size
        val anchoBarra = anchoHueco * 0.6f

        datos.forEachIndexed { indice, grupo ->
            val inicioHueco = margenIzquierdo + anchoHueco * indice
            val x = inicioHueco + (anchoHueco - anchoBarra) / 2f
            val altoBarra = altoGrafico * grupo.total / escala.maximo * progreso.value

            drawRoundRect(
                color = colorBarra,
                topLeft = Offset(x, origenY - altoBarra),
                size = Size(anchoBarra, altoBarra),
                cornerRadius = CornerRadius(4.dp.toPx())
            )

            val textoValor = medidorTexto.measure(text = grupo.total.toString(), style = estiloTexto)
            drawText(
                textLayoutResult = textoValor,
                topLeft = Offset(
                    x = x + (anchoBarra - textoValor.size.width) / 2f,
                    y = origenY - altoBarra - textoValor.size.height - 2.dp.toPx()
                )
            )

            val textoEtiqueta = medidorTexto.measure(
                text = grupo.etiqueta,
                style = estiloTexto,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                constraints = Constraints(maxWidth = anchoHueco.toInt().coerceAtLeast(1))
            )
            drawText(
                textLayoutResult = textoEtiqueta,
                topLeft = Offset(
                    x = inicioHueco + (anchoHueco - textoEtiqueta.size.width) / 2f,
                    y = origenY + 6.dp.toPx()
                )
            )
        }
    }
}