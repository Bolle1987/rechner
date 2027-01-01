/*
 * Rechner
 * Copyright (c) 2027 Bolle - https://github.com/Bolle1987
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package digital.boll.rechner.feature.geometry.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import digital.boll.rechner.feature.geometry.GeometryShape

/** Coordinates are fractions of the canvas size. */
@Composable
internal fun ShapeIcon(shape: GeometryShape, color: Color, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val stroke = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round)
    val painter = ShapePainter(this, color, stroke)
    with(painter) {
      when (shape) {
        GeometryShape.CIRCLE -> oval(0.1f, 0.1f, 0.8f, 0.8f)
        GeometryShape.RECTANGLE ->
          polygon(0.08f to 0.25f, 0.92f to 0.25f, 0.92f to 0.75f, 0.08f to 0.75f)
        GeometryShape.SQUARE ->
          polygon(0.15f to 0.15f, 0.85f to 0.15f, 0.85f to 0.85f, 0.15f to 0.85f)
        GeometryShape.TRIANGLE -> polygon(0.5f to 0.12f, 0.92f to 0.85f, 0.08f to 0.85f)
        GeometryShape.RIGHT_TRIANGLE -> {
          polygon(0.15f to 0.12f, 0.88f to 0.85f, 0.15f to 0.85f)
          line(0.15f to 0.7f, 0.3f to 0.7f)
          line(0.3f to 0.7f, 0.3f to 0.85f)
        }
        GeometryShape.TRAPEZOID ->
          polygon(0.3f to 0.25f, 0.7f to 0.25f, 0.92f to 0.75f, 0.08f to 0.75f)
        GeometryShape.ELLIPSE -> oval(0.05f, 0.25f, 0.9f, 0.5f)
        GeometryShape.SPHERE -> {
          oval(0.1f, 0.1f, 0.8f, 0.8f)
          oval(0.1f, 0.4f, 0.8f, 0.2f)
        }
        GeometryShape.CYLINDER -> {
          oval(0.2f, 0.08f, 0.6f, 0.2f)
          line(0.2f to 0.18f, 0.2f to 0.82f)
          line(0.8f to 0.18f, 0.8f to 0.82f)
          bottomArc(0.2f, 0.72f, 0.6f, 0.2f)
        }
        GeometryShape.CONE -> {
          line(0.5f to 0.08f, 0.2f to 0.82f)
          line(0.5f to 0.08f, 0.8f to 0.82f)
          oval(0.2f, 0.72f, 0.6f, 0.2f)
        }
        GeometryShape.CUBOID -> {
          polygon(0.08f to 0.35f, 0.68f to 0.35f, 0.68f to 0.9f, 0.08f to 0.9f)
          line(0.08f to 0.35f, 0.32f to 0.12f)
          line(0.32f to 0.12f, 0.92f to 0.12f)
          line(0.92f to 0.12f, 0.68f to 0.35f)
          line(0.92f to 0.12f, 0.92f to 0.67f)
          line(0.92f to 0.67f, 0.68f to 0.9f)
        }
        GeometryShape.PYRAMID -> {
          polygon(0.08f to 0.85f, 0.62f to 0.85f, 0.92f to 0.68f, 0.38f to 0.68f)
          line(0.5f to 0.08f, 0.08f to 0.85f)
          line(0.5f to 0.08f, 0.62f to 0.85f)
          line(0.5f to 0.08f, 0.92f to 0.68f)
        }
      }
    }
  }
}

private class ShapePainter(
  private val scope: DrawScope,
  private val color: Color,
  private val stroke: Stroke,
) {
  private fun point(fraction: Pair<Float, Float>) =
    Offset(fraction.first * scope.size.width, fraction.second * scope.size.height)

  fun polygon(vararg points: Pair<Float, Float>) {
    val path =
      Path().apply {
        val first = point(points.first())
        moveTo(first.x, first.y)
        points.drop(1).map(::point).forEach { lineTo(it.x, it.y) }
        close()
      }
    scope.drawPath(path, color, style = stroke)
  }

  fun line(from: Pair<Float, Float>, to: Pair<Float, Float>) =
    scope.drawLine(color, point(from), point(to), strokeWidth = stroke.width)

  fun oval(left: Float, top: Float, width: Float, height: Float) =
    scope.drawOval(color, point(left to top), scaledSize(width, height), style = stroke)

  fun bottomArc(left: Float, top: Float, width: Float, height: Float) =
    scope.drawArc(
      color = color,
      startAngle = 0f,
      sweepAngle = 180f,
      useCenter = false,
      topLeft = point(left to top),
      size = scaledSize(width, height),
      style = stroke,
    )

  private fun scaledSize(width: Float, height: Float) =
    Size(width * scope.size.width, height * scope.size.height)
}
