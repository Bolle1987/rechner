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

package digital.boll.rechner.feature.geometry

import kotlin.math.PI
import kotlin.math.sqrt

internal enum class GeometryInput {
  RADIUS,
  LENGTH,
  WIDTH,
  SIDE_LENGTH,
  SIDE_A,
  SIDE_B,
  SIDE_C,
  CATHETUS_A,
  CATHETUS_B,
  LEG_C,
  LEG_D,
  HEIGHT,
  SEMI_AXIS_A,
  SEMI_AXIS_B,
  BASE_SIDE,
}

/** [partial] shapes show every result whose inputs are filled instead of requiring all inputs. */
internal enum class GeometryShape(val inputs: List<GeometryInput>, val partial: Boolean = false) {
  CIRCLE(listOf(GeometryInput.RADIUS)),
  RECTANGLE(listOf(GeometryInput.LENGTH, GeometryInput.WIDTH)),
  SQUARE(listOf(GeometryInput.SIDE_LENGTH)),
  TRIANGLE(listOf(GeometryInput.SIDE_A, GeometryInput.SIDE_B, GeometryInput.SIDE_C)),
  RIGHT_TRIANGLE(listOf(GeometryInput.CATHETUS_A, GeometryInput.CATHETUS_B)),
  TRAPEZOID(
    listOf(
      GeometryInput.SIDE_A,
      GeometryInput.SIDE_B,
      GeometryInput.LEG_C,
      GeometryInput.LEG_D,
      GeometryInput.HEIGHT,
    ),
    partial = true,
  ),
  ELLIPSE(listOf(GeometryInput.SEMI_AXIS_A, GeometryInput.SEMI_AXIS_B)),
  SPHERE(listOf(GeometryInput.RADIUS)),
  CYLINDER(listOf(GeometryInput.RADIUS, GeometryInput.HEIGHT)),
  CONE(listOf(GeometryInput.RADIUS, GeometryInput.HEIGHT)),
  CUBOID(listOf(GeometryInput.LENGTH, GeometryInput.WIDTH, GeometryInput.HEIGHT)),
  PYRAMID(listOf(GeometryInput.BASE_SIDE, GeometryInput.HEIGHT)),
}

internal enum class GeometryOutput {
  AREA,
  PERIMETER,
  PERIMETER_APPROX,
  DIAMETER,
  DIAGONAL,
  HYPOTENUSE,
  VOLUME,
  SURFACE_AREA,
  LATERAL_SURFACE,
  SPACE_DIAGONAL,
  BASE_AREA,
}

internal enum class GeometryError {
  NOT_POSITIVE,
  TRIANGLE_INEQUALITY,
}

internal data class GeometryResult(
  val values: List<Pair<GeometryOutput, Double>> = emptyList(),
  val error: GeometryError? = null,
)

/** [inputs] are in the order of [GeometryShape.inputs], null for an empty field. */
internal fun calculateGeometry(shape: GeometryShape, inputs: List<Double?>): GeometryResult {
  require(inputs.size == shape.inputs.size) { "Expected ${shape.inputs.size} inputs" }
  if (shape.partial) return calculateTrapezoid(inputs.map { it ?: 0.0 })
  val values = inputs.map { it ?: return GeometryResult() }
  if (values.any { it <= 0.0 }) return GeometryResult(error = GeometryError.NOT_POSITIVE)
  return calculateComplete(shape, values)
}

private fun calculateComplete(shape: GeometryShape, values: List<Double>): GeometryResult =
  when (shape) {
    GeometryShape.CIRCLE -> {
      val (r) = values
      result(
        GeometryOutput.AREA to PI * r * r,
        GeometryOutput.PERIMETER to 2 * PI * r,
        GeometryOutput.DIAMETER to 2 * r,
      )
    }
    GeometryShape.RECTANGLE -> {
      val (a, b) = values
      result(
        GeometryOutput.AREA to a * b,
        GeometryOutput.PERIMETER to 2 * (a + b),
        GeometryOutput.DIAGONAL to sqrt(a * a + b * b),
      )
    }
    GeometryShape.SQUARE -> {
      val (a) = values
      result(
        GeometryOutput.AREA to a * a,
        GeometryOutput.PERIMETER to 4 * a,
        GeometryOutput.DIAGONAL to a * sqrt(2.0),
      )
    }
    GeometryShape.TRIANGLE -> calculateTriangle(values[0], values[1], values[2])
    GeometryShape.RIGHT_TRIANGLE -> {
      val (a, b) = values
      val hypotenuse = sqrt(a * a + b * b)
      result(
        GeometryOutput.HYPOTENUSE to hypotenuse,
        GeometryOutput.AREA to a * b / 2,
        GeometryOutput.PERIMETER to a + b + hypotenuse,
      )
    }
    GeometryShape.ELLIPSE -> {
      val (a, b) = values
      // Ramanujan's first approximation
      val perimeter = PI * (3 * (a + b) - sqrt((3 * a + b) * (a + 3 * b)))
      result(GeometryOutput.AREA to PI * a * b, GeometryOutput.PERIMETER_APPROX to perimeter)
    }
    GeometryShape.SPHERE -> {
      val (r) = values
      result(
        GeometryOutput.VOLUME to 4.0 / 3.0 * PI * r * r * r,
        GeometryOutput.SURFACE_AREA to 4 * PI * r * r,
      )
    }
    GeometryShape.CYLINDER -> {
      val (r, h) = values
      result(
        GeometryOutput.VOLUME to PI * r * r * h,
        GeometryOutput.LATERAL_SURFACE to 2 * PI * r * h,
        GeometryOutput.SURFACE_AREA to 2 * PI * r * (r + h),
      )
    }
    GeometryShape.CONE -> {
      val (r, h) = values
      val slantHeight = sqrt(r * r + h * h)
      result(
        GeometryOutput.VOLUME to PI * r * r * h / 3,
        GeometryOutput.LATERAL_SURFACE to PI * r * slantHeight,
        GeometryOutput.SURFACE_AREA to PI * r * (r + slantHeight),
      )
    }
    GeometryShape.CUBOID -> {
      val (l, w, h) = values
      result(
        GeometryOutput.VOLUME to l * w * h,
        GeometryOutput.SURFACE_AREA to 2 * (l * w + w * h + l * h),
        GeometryOutput.SPACE_DIAGONAL to sqrt(l * l + w * w + h * h),
      )
    }
    GeometryShape.PYRAMID -> {
      val (a, h) = values
      result(GeometryOutput.VOLUME to a * a * h / 3, GeometryOutput.BASE_AREA to a * a)
    }
    GeometryShape.TRAPEZOID -> error("Trapezoid is handled as partial shape")
  }

/** Area by Heron's formula; a negative radicand means the sides break the triangle inequality. */
private fun calculateTriangle(a: Double, b: Double, c: Double): GeometryResult {
  val perimeter = a + b + c
  val s = perimeter / 2
  val radicand = s * (s - a) * (s - b) * (s - c)
  return if (radicand < 0) {
    GeometryResult(
      values = listOf(GeometryOutput.PERIMETER to perimeter),
      error = GeometryError.TRIANGLE_INEQUALITY,
    )
  } else {
    result(GeometryOutput.AREA to sqrt(radicand), GeometryOutput.PERIMETER to perimeter)
  }
}

private fun calculateTrapezoid(values: List<Double>): GeometryResult {
  val (a, b, c, d, h) = values
  if (values.any { it < 0.0 }) return GeometryResult(error = GeometryError.NOT_POSITIVE)
  val outputs = buildList {
    if (a > 0 && b > 0 && h > 0) add(GeometryOutput.AREA to (a + b) / 2 * h)
    if (listOf(a, b, c, d).all { it > 0 }) add(GeometryOutput.PERIMETER to a + b + c + d)
  }
  return GeometryResult(outputs)
}

private fun result(vararg values: Pair<GeometryOutput, Double>) = GeometryResult(values.toList())
