package br.com.planoconcursos.ui

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.planoconcursos.R

private fun num(v: Float) = if (v % 1f == 0f) v.toInt().toString() else "%.1f".format(v)

/** data = (acertos, erros) de Específico, Matemática e Português. */
@Composable
fun Charts(data: List<Pair<Float, Float>>) {
    val names = listOf(stringResource(R.string.spec), stringResource(R.string.math), stringResource(R.string.port))
    val ink = MaterialTheme.colorScheme.onSurface.toArgb()
    val max = data.maxOf { it.first + it.second }.coerceAtLeast(1f)

    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("■ " + stringResource(R.string.total), color = ChartColors.total)
        Text("■ " + stringResource(R.string.hits), color = ChartColors.hits)
        Text("■ " + stringResource(R.string.misses), color = ChartColors.misses)
    }
    Canvas(Modifier.fillMaxWidth().height(220.dp)) {
        val paint = Paint().apply {
            color = ink; textSize = 11.sp.toPx(); textAlign = Paint.Align.CENTER; isAntiAlias = true
        }
        val group = size.width / 3
        val bar = group / 4
        val base = size.height - 20.dp.toPx()
        data.forEachIndexed { g, (h, m) ->
            listOf(h + m to ChartColors.total, h to ChartColors.hits, m to ChartColors.misses)
                .forEachIndexed { i, (v, color) ->
                    val tall = v / max * (base - 16.dp.toPx())
                    val x = g * group + bar * (i + 0.5f)
                    drawRect(color, Offset(x, base - tall), Size(bar * 0.9f, tall))
                    drawContext.canvas.nativeCanvas.drawText(num(v), x + bar * 0.45f, base - tall - 4.dp.toPx(), paint)
                }
            drawContext.canvas.nativeCanvas.drawText(names[g], g * group + group / 2, size.height - 4.dp.toPx(), paint)
        }
    }
    Row(Modifier.fillMaxWidth()) {
        data.forEachIndexed { i, (h, m) ->
            Column(Modifier.weight(1f).padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(Modifier.fillMaxWidth().aspectRatio(1f)) {
                    // anel cinza = total; fatias = acertos e erros
                    drawCircle(ChartColors.total, size.minDimension / 2 - 3.dp.toPx(), style = Stroke(6.dp.toPx()))
                    if (h + m > 0) {
                        val inset = 10.dp.toPx()
                        val area = Size(size.width - 2 * inset, size.height - 2 * inset)
                        val sweep = 360f * h / (h + m)
                        drawArc(ChartColors.hits, -90f, sweep, true, Offset(inset, inset), area)
                        drawArc(ChartColors.misses, sweep - 90f, 360f - sweep, true, Offset(inset, inset), area)
                    }
                }
                val percent = if (h + m == 0f) 0 else (h * 100 / (h + m) + 0.5f).toInt()
                Text(names[i], textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
                Text(
                    stringResource(R.string.questions_n, num(h + m)),
                    textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall,
                )
                Text("${num(h)} ($percent%)", color = ChartColors.hits)
                Text(num(m), color = ChartColors.misses)
            }
        }
    }
}
