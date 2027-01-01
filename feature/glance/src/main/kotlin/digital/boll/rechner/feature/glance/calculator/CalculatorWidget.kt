/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2026 Elshan Agaev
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

package digital.boll.rechner.feature.glance.calculator

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.util.Log
import android.view.View
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.key
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.LocalGlanceId
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.unit.ColorProvider
import digital.boll.rechner.core.common.ClearKeyLabel
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.KeypadLayout
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.datastore.CalculatorPreferences
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.datastore.UserPreferencesRepository.Defaults.DEFAULT_DIGITS_PRECISION
import digital.boll.rechner.core.ui.textfield.formatExpression
import digital.boll.rechner.feature.glance.R
import digital.boll.rechner.feature.glance.common.IconButton
import digital.boll.rechner.feature.glance.common.LoadingUI
import digital.boll.rechner.feature.glance.common.LocalRechnerGlanceColors
import digital.boll.rechner.feature.glance.common.RechnerGlanceTheme
import digital.boll.rechner.feature.glance.common.WidgetTheme
import digital.boll.rechner.feature.glance.common.KEY_REDRAW_AT_MS
import digital.boll.rechner.feature.glance.common.systemColorProviders
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class CalculatorWidget : GlanceAppWidget(), KoinComponent {
  override val sizeMode = SizeMode.Responsive(setOf(SMALL, MEDIUM, BIG))

  override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

  companion object {
    internal val KEY_INPUT = stringPreferencesKey("input")
    internal val KEY_OUTPUT = stringPreferencesKey("output")
    internal val KEY_EQUAL_CLICKED = booleanPreferencesKey("equal_clicked")
    internal val KEY_DIGITS_PRECISION = intPreferencesKey("digits_precision")

    internal val SMALL = DpSize(200.dp, 250.dp)
    internal val MEDIUM = DpSize(200.dp, 350.dp)
    internal val BIG = DpSize(200.dp, 400.dp)
  }

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    try {
      val userPrefsRepository by inject<UserPreferencesRepository>()
      val initialAppPrefs = userPrefsRepository.appPrefs.first()
      val initialCalculatorPrefs = userPrefsRepository.calculatorPrefs.first()
      provideContent {
        val appPrefs = userPrefsRepository.appPrefs.collectAsState(initialAppPrefs).value
        key(currentState<Preferences>()[KEY_REDRAW_AT_MS]) {
          CompositionLocalProvider(
            LocalConfiguration provides Configuration(context.resources.configuration)
          ) {
            val calculatorPrefs = userPrefsRepository.calculatorPrefs.collectAsState(initialCalculatorPrefs).value
            val state = currentState<Preferences>()

            LaunchedEffect(calculatorPrefs) {
              if (state[KEY_DIGITS_PRECISION] == calculatorPrefs.digitsPrecision) return@LaunchedEffect
              updateAppWidgetState(context, id) { it.updatePrecision(calculatorPrefs.digitsPrecision) }
              this@CalculatorWidget.update(context, id)
            }

            WidgetTheme(appPrefs) {
              ReadyUI(
                appPrefs = calculatorPrefs,
                input = state[KEY_INPUT] ?: "",
                output = state[KEY_OUTPUT] ?: "",
                inputIsResult = state[KEY_EQUAL_CLICKED] ?: false,
              )
            }
          }
        }
      }
    } catch (e: Exception) {
      Log.e("CalculatorWidget", "Error: $e")
      provideContent {
        CompositionLocalProvider(
          LocalConfiguration provides Configuration(context.resources.configuration),
          LocalRechnerGlanceColors provides systemColorProviders(context, isAmoledEnabled = false),
        ) {
          LoadingUI(actionRunCallback<RestartCalculatorWidget>())
        }
      }
    }
  }
}

internal suspend fun MutablePreferences.updatePrecision(precision: Int) {
  this[CalculatorWidget.KEY_DIGITS_PRECISION] = precision
  if (this[CalculatorWidget.KEY_EQUAL_CLICKED] == true || this[CalculatorWidget.KEY_OUTPUT].isNullOrEmpty()) return
  this[CalculatorWidget.KEY_OUTPUT] = calculate(this[CalculatorWidget.KEY_INPUT].orEmpty(), precision)
}

@Composable
private fun ReadyUI(
  appPrefs: CalculatorPreferences,
  input: String,
  output: String,
  inputIsResult: Boolean,
) {
  Column(
    modifier =
      GlanceModifier.appWidgetBackground()
        .background(RechnerGlanceTheme.colors.surfaceContainer)
        .fillMaxSize()
  ) {
    val formatterSymbols = appPrefs.formatterSymbols
    val uiSectionModifier = GlanceModifier.fillMaxWidth()

    if (LocalSize.current.height == CalculatorWidget.BIG.height) {
      ActionButtons(
        modifier = uiSectionModifier.background(RechnerGlanceTheme.colors.surfaceVariant),
        result = output.ifEmpty { input },
        launchAction =
          if (input.isEmpty()) launchAction(LocalContext.current)
          else openCalculationAction(LocalContext.current, appWidgetId()),
        formatterSymbols = formatterSymbols,
      )
    }

    TextFields(
      modifier =
        uiSectionModifier.background(RechnerGlanceTheme.colors.surfaceVariant).defaultWeight(),
      input = input,
      formatterSymbols = formatterSymbols,
      output = output,
      inputIsResult = inputIsResult,
    )

    CalculatorKeyboard(
      modifier = uiSectionModifier,
      addTokenAction = AddTokenAction.Companion::create,
      clearInputAction = ClearInputAction.Companion::create,
      addBracketAction = AddBracketAction.Companion::create,
      deleteTokenAction = DeleteTokenAction.Companion::create,
      equalAction = EqualAction.Companion::create,
      useDot = formatterSymbols.decimalSeparator == Token.Digit.DOT,
      keypadLayout = appPrefs.keypadLayout,
      clearKeyLabel = appPrefs.clearKeyLabel,
    )
  }
}

@Composable
private fun ActionButtons(
  modifier: GlanceModifier,
  result: String,
  launchAction: Action,
  formatterSymbols: FormatterSymbols,
) {
  Row(modifier = modifier) {
    val buttonModifier = GlanceModifier.fillMaxWidth().defaultWeight()

    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.primary,
      iconRes = R.drawable.content_copy,
      onClick =
        CopyResultAction.create(
          result.formatExpression(formatterSymbols),
          formatterSymbols.groupingSeparator,
        ),
    )
    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.primary,
      iconRes = R.drawable.open_in_new,
      onClick = launchAction,
    )
  }
}

@Composable
private fun appWidgetId(): Int =
  GlanceAppWidgetManager(LocalContext.current).getAppWidgetId(LocalGlanceId.current)

@Composable
private fun TextFields(
  modifier: GlanceModifier,
  input: String,
  formatterSymbols: FormatterSymbols,
  output: String,
  inputIsResult: Boolean,
) {
  val context = LocalContext.current
  val calculation = input.formatExpression(formatterSymbols)
  val views = RemoteViews(context.packageName, R.layout.widget_numbers)
  views.setNumber(context, R.id.widget_calculation, if (inputIsResult) "" else calculation, 1f)
  views.setNumber(context, R.id.widget_result, if (inputIsResult) calculation else "", 1f)
  views.setNumber(context, R.id.widget_preview, output.formatExpression(formatterSymbols), 0.5f)
  views.setViewVisibility(
    R.id.widget_preview_row,
    if (LocalSize.current.height >= CalculatorWidget.MEDIUM.height) View.VISIBLE else View.GONE,
  )
  AndroidRemoteViews(views, modifier)
}

@Composable
private fun RemoteViews.setNumber(context: Context, viewId: Int, text: String, alpha: Float) {
  val color = RechnerGlanceTheme.colors.onSurfaceVariant
  setTextViewText(viewId, text)
  setColorInt(
    viewId,
    "setTextColor",
    color.toArgb(context, Configuration.UI_MODE_NIGHT_NO, alpha),
    color.toArgb(context, Configuration.UI_MODE_NIGHT_YES, alpha),
  )
}

@SuppressLint("RestrictedApi")
private fun ColorProvider.toArgb(context: Context, nightMode: Int, alpha: Float): Int {
  val configuration = Configuration(context.resources.configuration)
  configuration.uiMode =
    configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv() or nightMode
  return getColor(context.createConfigurationContext(configuration)).copy(alpha = alpha).toArgb()
}

@Suppress("unused")
@OptIn(ExperimentalGlancePreviewApi::class)
@Composable
@Preview
private fun PreviewWidget() {
  ReadyUI(
    appPrefs =
      CalculatorPreferences(
        radianMode = false,
        formatterSymbols = FormatterSymbols(Token.SPACE, Token.PERIOD, false),
        fractionalOutput = false,
        keypadLayout = KeypadLayout.Default,
        inverseMode = false,
        clearKeyLabel = ClearKeyLabel.Default,
        digitsPrecision = DEFAULT_DIGITS_PRECISION,
        additionalButtons = false,
        partialHistoryView = false,
        steppedPartialHistoryView = false,
        initialPartialHistoryView = false,
        openHistoryViewButton = false,
      ),
    input = "123+456",
    output = "789.012",
    inputIsResult = false,
  )
}
