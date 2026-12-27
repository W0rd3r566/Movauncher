package org.w0rd3r.movauncher.feature.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.w0rd3r.movauncher.ui.expressive.systemAnimationsOn

/** A miniature workspace drawn in one layer. The same loop demonstrates all three gestures. */
@Composable
internal fun GestureDemo() {
    val animate = systemAnimationsOn()
    val phase = if (animate) rememberInfiniteTransition(label = "gestures").animateFloat(
        0f, 3f, infiniteRepeatable(tween(7200, easing = LinearEasing)), label = "lesson",
    ) else remember { mutableFloatStateOf(.6f) }
    Canvas(Modifier.fillMaxWidth().height(166.dp).padding(vertical = 8.dp)) {
        val scale = minOf(size.width / 310f, size.height / 150f)
        val active = phase.value.toInt().coerceIn(0, 2)
        val t = phase.value - active
        val up = FastOutSlowInEasing.transform(((t - .12f) / .42f).coerceIn(0f,1f))
        val progress = up * (1f - FastOutSlowInEasing.transform(((t - .76f) / .24f).coerceIn(0f,1f)))
        val mint = Color(0xFFA0F6DC)
        val iris = Color(0xFFC9AEFF)
        fun at(x: Float,y: Float) = Offset(center.x + x*scale, y*scale)
        fun panel(x: Float,y: Float,w: Float,h: Float,r: Float, color: Color) {
            drawRoundRect(color, at(x,y), Size(w*scale,h*scale), CornerRadius(r*scale))
        }
        panel(-122f,0f,244f,150f,26f,Color.White.copy(.10f))
        panel(-99f,18f,64f,8f,4f,iris)
        panel(-99f,33f,40f,4f,2f,Color.White.copy(.52f))
        repeat(5) { i -> drawCircle(if(i%2==0) mint else iris, 11*scale, at(-82f+i*41,123f)) }
        val finger = when(active) {
            0 -> {
                val y = 124 - progress * 101
                panel(-111f,y,222f,138-y,16f,Color(0xFF403963).copy(progress))
                repeat(15) { i -> drawCircle((if (i%2==0) mint else iris).copy(progress), 9*scale,
                    at(-80f+i%5*40, y+(138-y)*(.18f+.32f*(i/5)))) }
                y
            }
            1 -> {
                repeat(3) { i ->
                    val y = 8 + i*36*progress
                    panel(-109f,y,218f,31*progress,12f,iris.copy(progress))
                    panel(-91f,y+14*progress,90f,4*progress,2f,Color(0xFF312444).copy(progress))
                }
                8 + progress*108
            }
            else -> {
                repeat(3) { i ->
                    panel(-59f,24f+i*30f,118f,28f,9f,mint.copy(progress))
                    panel(-45f,36f+i*30f,62f,4f,2f,Color(0xFF15362C).copy(progress))
                }
                73f
            }
        }
        val point=at(if(active==2) 76f else 0f, finger)
        drawCircle(Color.White.copy(.26f), (13+9*progress)*scale, point)
        drawCircle(Color.White, 7*scale,point)
    }
}
