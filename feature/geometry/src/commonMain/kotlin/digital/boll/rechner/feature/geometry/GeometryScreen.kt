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

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.common.KMathContext
import digital.boll.rechner.core.common.KRoundingMode
import digital.boll.rechner.core.common.collectAsStateWithLifecycleKMP
import digital.boll.rechner.core.common.toFormattedString
import digital.boll.rechner.core.designsystem.shapes.Sizes
import digital.boll.rechner.core.ui.DrawerButton
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.HeaderTitle
import digital.boll.rechner.core.ui.ScaffoldWithTopBar
import digital.boll.rechner.core.ui.TextFieldBox
import digital.boll.rechner.core.ui.TextFieldRow
import digital.boll.rechner.core.ui.cardBackground
import digital.boll.rechner.core.ui.rowSubtitle
import digital.boll.rechner.core.ui.textfield.DecimalSeparatorInputTransformation
import digital.boll.rechner.core.ui.textfield.OutlinedDecimalTextField
import digital.boll.rechner.core.ui.textfield.formatExpression
import digital.boll.rechner.core.ui.textfield.toPlainDecimalOrNull
import digital.boll.rechner.feature.geometry.components.ShapeIcon
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.geometry_area
import rechner.core.common.generated.resources.geometry_base_area
import rechner.core.common.generated.resources.geometry_base_side
import rechner.core.common.generated.resources.geometry_cathetus_a
import rechner.core.common.generated.resources.geometry_cathetus_b
import rechner.core.common.generated.resources.geometry_circle
import rechner.core.common.generated.resources.geometry_cone
import rechner.core.common.generated.resources.geometry_cuboid
import rechner.core.common.generated.resources.geometry_cylinder
import rechner.core.common.generated.resources.geometry_description
import rechner.core.common.generated.resources.geometry_diagonal
import rechner.core.common.generated.resources.geometry_diameter
import rechner.core.common.generated.resources.geometry_ellipse
import rechner.core.common.generated.resources.geometry_error_not_positive
import rechner.core.common.generated.resources.geometry_error_triangle
import rechner.core.common.generated.resources.geometry_height
import rechner.core.common.generated.resources.geometry_hypotenuse
import rechner.core.common.generated.resources.geometry_lateral_surface
import rechner.core.common.generated.resources.geometry_leg_c
import rechner.core.common.generated.resources.geometry_leg_d
import rechner.core.common.generated.resources.geometry_length
import rechner.core.common.generated.resources.geometry_perimeter
import rechner.core.common.generated.resources.geometry_perimeter_approx
import rechner.core.common.generated.resources.geometry_pyramid
import rechner.core.common.generated.resources.geometry_radius
import rechner.core.common.generated.resources.geometry_rectangle
import rechner.core.common.generated.resources.geometry_right_triangle
import rechner.core.common.generated.resources.geometry_semi_axis_a
import rechner.core.common.generated.resources.geometry_semi_axis_b
import rechner.core.common.generated.resources.geometry_side_a
import rechner.core.common.generated.resources.geometry_side_b
import rechner.core.common.generated.resources.geometry_side_c
import rechner.core.common.generated.resources.geometry_side_length
import rechner.core.common.generated.resources.geometry_space_diagonal
import rechner.core.common.generated.resources.geometry_sphere
import rechner.core.common.generated.resources.geometry_square
import rechner.core.common.generated.resources.geometry_surface_area
import rechner.core.common.generated.resources.geometry_title
import rechner.core.common.generated.resources.geometry_trapezoid
import rechner.core.common.generated.resources.geometry_triangle
import rechner.core.common.generated.resources.geometry_volume
import rechner.core.common.generated.resources.geometry_width

@Composable
internal fun GeometryRoute(openDrawer: () -> Unit) {
  val viewModel: GeometryViewModel = koinViewModel()
  when (val uiState = viewModel.uiState.collectAsStateWithLifecycleKMP().value) {
    GeometryUIState.Loading -> EmptyScreen()
    is GeometryUIState.Ready ->
      GeometryScreen(
        uiState = uiState,
        selectShape = viewModel::selectShape,
        openDrawer = openDrawer,
      )
  }
}

@Composable
private fun GeometryScreen(
  uiState: GeometryUIState.Ready,
  selectShape: (GeometryShape) -> Unit,
  openDrawer: () -> Unit,
) {
  val result by
    remember(uiState.shape, uiState.fields) {
      derivedStateOf {
        calculateGeometry(
          uiState.shape,
          uiState.fields.map { it.text.toPlainDecimalOrNull()?.toDoubleOrNull() },
        )
      }
    }

  ScaffoldWithTopBar(
    title = { HeaderTitle(stringResource(Res.string.geometry_title)) },
    navigationIcon = { DrawerButton(openDrawer) },
  ) { paddingValues ->
    Column(
      modifier =
        Modifier.verticalScroll(rememberScrollState())
          .padding(paddingValues)
          .padding(16.dp)
          .fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text = stringResource(Res.string.geometry_description),
        style = MaterialTheme.typography.bodyLarge,
        color = rowSubtitle(),
      )

      ShapeGrid(selected = uiState.shape, selectShape = selectShape)

      TextFieldBox(modifier = Modifier.fillMaxWidth()) {
        uiState.shape.inputs.forEachIndexed { index, input ->
          TextFieldRow {
            GeometryTextField(
              modifier = Modifier.weight(1f),
              state = uiState.fields[index],
              label = stringResource(input.label),
              formatterSymbols = uiState.formatterSymbols,
              imeAction =
                if (index == uiState.shape.inputs.lastIndex) ImeAction.Done else ImeAction.Next,
            )
          }
        }
      }

      result.error?.let { error ->
        Text(
          text = stringResource(error.message),
          modifier =
            Modifier.clip(MaterialTheme.shapes.extraLarge)
              .background(MaterialTheme.colorScheme.errorContainer)
              .padding(Sizes.large)
              .fillMaxWidth(),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onErrorContainer,
        )
      }

      if (result.values.isNotEmpty()) {
        Column(
          modifier =
            Modifier.clip(MaterialTheme.shapes.extraLarge)
              .background(cardBackground())
              .padding(Sizes.large)
              .fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(Sizes.medium),
        ) {
          result.values.forEach { (output, value) ->
            Column {
              Text(
                text = stringResource(output.label),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = formatResult(value, uiState.formatterSymbols),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ShapeGrid(selected: GeometryShape, selectShape: (GeometryShape) -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(Sizes.small)) {
    GeometryShape.entries.chunked(GRID_COLUMNS).forEach { row ->
      Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(Sizes.small),
      ) {
        row.forEach { shape ->
          val isSelected = shape == selected
          val contentColor =
            if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant
          Column(
            modifier =
              Modifier.weight(1f)
                .fillMaxHeight()
                .clip(MaterialTheme.shapes.large)
                .background(
                  if (isSelected) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceContainer
                )
                .clickable(role = Role.RadioButton) { selectShape(shape) }
                .padding(vertical = Sizes.small, horizontal = Sizes.extraSmall),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Sizes.extraSmall),
          ) {
            ShapeIcon(shape = shape, color = contentColor, modifier = Modifier.size(32.dp))
            Text(
              text = stringResource(shape.label),
              style = MaterialTheme.typography.labelMedium,
              color = contentColor,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun GeometryTextField(
  modifier: Modifier,
  state: TextFieldState,
  label: String,
  formatterSymbols: FormatterSymbols,
  imeAction: ImeAction,
) {
  OutlinedDecimalTextField(
    modifier = modifier,
    state = state,
    label = { Text(label) },
    colors =
      OutlinedTextFieldDefaults.colors(
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
      ),
    inputTransformation =
      remember(formatterSymbols) {
        DecimalSeparatorInputTransformation(formatterSymbols.decimalSeparator)
      },
    outputTransformation = null,
    imeAction = imeAction,
  )
}

private fun formatResult(value: Double, formatterSymbols: FormatterSymbols): String {
  if (value.isNaN() || value.isInfinite()) return "—"
  return KBigDecimal(value.toString(), KMathContext(SIGNIFICANT_DIGITS, KRoundingMode.HALF_EVEN))
    .toFormattedString(SIGNIFICANT_DIGITS)
    .formatExpression(formatterSymbols)
}

private val GeometryShape.label: StringResource
  get() =
    when (this) {
      GeometryShape.CIRCLE -> Res.string.geometry_circle
      GeometryShape.RECTANGLE -> Res.string.geometry_rectangle
      GeometryShape.SQUARE -> Res.string.geometry_square
      GeometryShape.TRIANGLE -> Res.string.geometry_triangle
      GeometryShape.RIGHT_TRIANGLE -> Res.string.geometry_right_triangle
      GeometryShape.TRAPEZOID -> Res.string.geometry_trapezoid
      GeometryShape.ELLIPSE -> Res.string.geometry_ellipse
      GeometryShape.SPHERE -> Res.string.geometry_sphere
      GeometryShape.CYLINDER -> Res.string.geometry_cylinder
      GeometryShape.CONE -> Res.string.geometry_cone
      GeometryShape.CUBOID -> Res.string.geometry_cuboid
      GeometryShape.PYRAMID -> Res.string.geometry_pyramid
    }

private val GeometryInput.label: StringResource
  get() =
    when (this) {
      GeometryInput.RADIUS -> Res.string.geometry_radius
      GeometryInput.LENGTH -> Res.string.geometry_length
      GeometryInput.WIDTH -> Res.string.geometry_width
      GeometryInput.SIDE_LENGTH -> Res.string.geometry_side_length
      GeometryInput.SIDE_A -> Res.string.geometry_side_a
      GeometryInput.SIDE_B -> Res.string.geometry_side_b
      GeometryInput.SIDE_C -> Res.string.geometry_side_c
      GeometryInput.CATHETUS_A -> Res.string.geometry_cathetus_a
      GeometryInput.CATHETUS_B -> Res.string.geometry_cathetus_b
      GeometryInput.LEG_C -> Res.string.geometry_leg_c
      GeometryInput.LEG_D -> Res.string.geometry_leg_d
      GeometryInput.HEIGHT -> Res.string.geometry_height
      GeometryInput.SEMI_AXIS_A -> Res.string.geometry_semi_axis_a
      GeometryInput.SEMI_AXIS_B -> Res.string.geometry_semi_axis_b
      GeometryInput.BASE_SIDE -> Res.string.geometry_base_side
    }

private val GeometryOutput.label: StringResource
  get() =
    when (this) {
      GeometryOutput.AREA -> Res.string.geometry_area
      GeometryOutput.PERIMETER -> Res.string.geometry_perimeter
      GeometryOutput.PERIMETER_APPROX -> Res.string.geometry_perimeter_approx
      GeometryOutput.DIAMETER -> Res.string.geometry_diameter
      GeometryOutput.DIAGONAL -> Res.string.geometry_diagonal
      GeometryOutput.HYPOTENUSE -> Res.string.geometry_hypotenuse
      GeometryOutput.VOLUME -> Res.string.geometry_volume
      GeometryOutput.SURFACE_AREA -> Res.string.geometry_surface_area
      GeometryOutput.LATERAL_SURFACE -> Res.string.geometry_lateral_surface
      GeometryOutput.SPACE_DIAGONAL -> Res.string.geometry_space_diagonal
      GeometryOutput.BASE_AREA -> Res.string.geometry_base_area
    }

private val GeometryError.message: StringResource
  get() =
    when (this) {
      GeometryError.NOT_POSITIVE -> Res.string.geometry_error_not_positive
      GeometryError.TRIANGLE_INEQUALITY -> Res.string.geometry_error_triangle
    }

private const val GRID_COLUMNS = 4
private const val SIGNIFICANT_DIGITS = 10
