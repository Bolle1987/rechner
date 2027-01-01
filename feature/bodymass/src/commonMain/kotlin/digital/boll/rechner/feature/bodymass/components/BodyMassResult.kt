/*
 * Unitto is a calculator for Android
 * Copyright (c) 2024-2026 Elshan Agaev
 * Copyright (c) 2027 Bolle (changes) - https://github.com/Bolle1987
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package digital.boll.rechner.feature.bodymass.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.designsystem.shapes.Sizes
import digital.boll.rechner.core.ui.cardBackground
import digital.boll.rechner.core.ui.textfield.formatExpression
import digital.boll.rechner.feature.bodymass.formatNormalWeightRange
import digital.boll.rechner.feature.bodymass.roundBodyMass
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.body_mass_normal
import rechner.core.common.generated.resources.body_mass_normal_weight
import rechner.core.common.generated.resources.body_mass_obese_1
import rechner.core.common.generated.resources.body_mass_obese_2
import rechner.core.common.generated.resources.body_mass_obese_3
import rechner.core.common.generated.resources.body_mass_overweight
import rechner.core.common.generated.resources.body_mass_underweight

@Composable
internal fun BodyMassResult(
  modifier: Modifier = Modifier,
  value: KBigDecimal,
  range: Pair<KBigDecimal, KBigDecimal>,
  rangeSuffix: String,
  formatterSymbols: FormatterSymbols,
) {
  val roundedValue = remember(value) { roundBodyMass(value) }
  val formattedValue =
    remember(roundedValue, formatterSymbols) {
      roundedValue.toPlainString().formatExpression(formatterSymbols)
    }

  val formattedRange =
    remember(range, formatterSymbols, rangeSuffix) {
      formatNormalWeightRange(range, rangeSuffix, formatterSymbols)
    }

  val classification = remember(roundedValue) { getBodyMassData(roundedValue) }
  val classificationText = textOn(classification.color)

  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
    Column(
      modifier =
        Modifier.clip(MaterialTheme.shapes.extraLarge)
          .background(classification.color)
          .padding(Sizes.large)
          .fillMaxWidth()
    ) {
      Text(
        text = stringResource(classification.classification),
        style = MaterialTheme.typography.displaySmall,
        color = classificationText,
      )
      Text(
        text = formattedValue,
        style = MaterialTheme.typography.bodyLarge,
        color = classificationText,
      )
    }

    Column(
      modifier =
        Modifier.clip(MaterialTheme.shapes.extraLarge)
          .background(cardBackground())
          .padding(Sizes.large)
          .fillMaxWidth()
    ) {
      Text(
        text = formattedRange,
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = stringResource(Res.string.body_mass_normal_weight),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun textOn(tint: Color): Color {
  val text = MaterialTheme.colorScheme.onSurface
  val surface = tint.compositeOver(MaterialTheme.colorScheme.surfaceContainer).luminance() + 0.05f
  val ink = text.luminance() + 0.05f
  return when {
    maxOf(surface, ink) / minOf(surface, ink) >= 3f -> text
    1.05f / surface >= surface / 0.05f -> Color.White
    else -> Color.Black
  }
}

@Immutable
private data class BodyMassData(
  val minValue: KBigDecimal,
  val color: Color,
  val classification: StringResource,
)

@Stable
private fun getBodyMassData(value: KBigDecimal): BodyMassData =
  indexes.first { value >= it.minValue }

private val indexes by lazy {
  listOf(
    BodyMassData(
      minValue = KBigDecimal("40"),
      color = Color(0x80FF2323),
      classification = Res.string.body_mass_obese_3,
    ),
    BodyMassData(
      minValue = KBigDecimal("35"),
      color = Color(0x80F85F31),
      classification = Res.string.body_mass_obese_2,
    ),
    BodyMassData(
      minValue = KBigDecimal("30"),
      color = Color(0x80FF9634),
      classification = Res.string.body_mass_obese_1,
    ),
    BodyMassData(
      minValue = KBigDecimal("25"),
      color = Color(0x80DBEC18),
      classification = Res.string.body_mass_overweight,
    ),
    BodyMassData(
      minValue = KBigDecimal("18.5"),
      color = Color(0x805BF724),
      classification = Res.string.body_mass_normal,
    ),
    BodyMassData(
      minValue = KBigDecimal("0"),
      color = Color(0x800EACDD),
      classification = Res.string.body_mass_underweight,
    ),
  )
}

@Preview
@Composable
private fun PreviewBodyMassResult() {
  BodyMassResult(
    value = KBigDecimal(18.5),
    range = KBigDecimal(50.0) to KBigDecimal(80.0),
    rangeSuffix = "kg",
    formatterSymbols = FormatterSymbols(Token.SPACE, Token.PERIOD, false),
  )
}
