/*
 * Unitto is a calculator for Android
 * Copyright (c) 2024-2025 Elshan Agaev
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

import android.appwidget.AppWidgetManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.text.TextRange
import androidx.core.net.toUri
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.common.isExpression
import digital.boll.rechner.core.common.toFormattedString
import digital.boll.rechner.core.datastore.UserPreferencesRepository.Defaults.DEFAULT_DIGITS_PRECISION
import digital.boll.rechner.core.expression.Expression
import digital.boll.rechner.core.navigation.CalculatorStartRoute
import digital.boll.rechner.core.navigation.WidgetCalculation
import digital.boll.rechner.core.navigation.deepLink
import digital.boll.rechner.core.ui.textfield.addBracket
import digital.boll.rechner.core.ui.textfield.addTokens
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AddTokenAction : ActionCallback {
  companion object {
    private val EXTRA_TOKEN_TO_ADD = ActionParameters.Key<String>("digital.boll.rechner.extra.TOKEN_TO_ADD")

    fun create(tokenToAdd: String) =
      actionRunCallback<AddTokenAction>(actionParametersOf(EXTRA_TOKEN_TO_ADD to tokenToAdd))
  }

  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    val tokenToAdd = parameters[EXTRA_TOKEN_TO_ADD] ?: ""
    updateAppWidgetState(context, glanceId) { state ->
      val isEqualClicked = state[CalculatorWidget.KEY_EQUAL_CLICKED] ?: false
      // Clear input if equal is clicked and new token is a Digit
      if (isEqualClicked && tokenToAdd in Token.Digit.allWithDot) {
        state[CalculatorWidget.KEY_INPUT] = ""
        state[CalculatorWidget.KEY_OUTPUT] = ""
      }

      val currentInput = state[CalculatorWidget.KEY_INPUT] ?: ""
      val newInput = currentInput.addToken(tokenToAdd)
      val precision = state[CalculatorWidget.KEY_DIGITS_PRECISION] ?: DEFAULT_DIGITS_PRECISION
      val newOutput = calculate(newInput, precision)
      state[CalculatorWidget.KEY_INPUT] = newInput
      state[CalculatorWidget.KEY_OUTPUT] = newOutput
      state[CalculatorWidget.KEY_EQUAL_CLICKED] = false
    }
    CalculatorWidget().update(context, glanceId)
  }
}

internal class AddBracketAction : ActionCallback {
  companion object {
    fun create() = actionRunCallback<AddBracketAction>()
  }

  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    updateAppWidgetState(context, glanceId) { state ->
      val currentInput = state[CalculatorWidget.KEY_INPUT] ?: ""
      val newInput = currentInput.addBracket()
      val precision = state[CalculatorWidget.KEY_DIGITS_PRECISION] ?: DEFAULT_DIGITS_PRECISION
      val newOutput = calculate(newInput, precision)
      state[CalculatorWidget.KEY_INPUT] = newInput
      state[CalculatorWidget.KEY_OUTPUT] = newOutput
      state[CalculatorWidget.KEY_EQUAL_CLICKED] = false
    }
    CalculatorWidget().update(context, glanceId)
  }
}

internal class DeleteTokenAction : ActionCallback {
  companion object {
    fun create() = actionRunCallback<DeleteTokenAction>()
  }

  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    updateAppWidgetState(context, glanceId) { state ->
      val currentInput = state[CalculatorWidget.KEY_INPUT] ?: ""
      val newInput = currentInput.dropLast(1)
      val precision = state[CalculatorWidget.KEY_DIGITS_PRECISION] ?: DEFAULT_DIGITS_PRECISION
      val newOutput = calculate(newInput, precision)
      state[CalculatorWidget.KEY_INPUT] = newInput
      state[CalculatorWidget.KEY_OUTPUT] = newOutput
      state[CalculatorWidget.KEY_EQUAL_CLICKED] = false
    }
    CalculatorWidget().update(context, glanceId)
  }
}

internal class EqualAction : ActionCallback {
  companion object {
    fun create() = actionRunCallback<EqualAction>()
  }

  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    updateAppWidgetState(context, glanceId) { state ->
      val currentInput = state[CalculatorWidget.KEY_INPUT] ?: ""
      val precision = state[CalculatorWidget.KEY_DIGITS_PRECISION] ?: DEFAULT_DIGITS_PRECISION
      val calculation = calculate(currentInput, precision)
      if (calculation == "") {
        state[CalculatorWidget.KEY_EQUAL_CLICKED] = false
      } else {
        state[CalculatorWidget.KEY_INPUT] = calculation
        state[CalculatorWidget.KEY_OUTPUT] = ""
        state[CalculatorWidget.KEY_EQUAL_CLICKED] = true
      }
    }
    CalculatorWidget().update(context, glanceId)
  }
}

internal class ClearInputAction : ActionCallback {
  companion object {
    fun create() = actionRunCallback<ClearInputAction>()
  }

  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    updateAppWidgetState(context, glanceId) { state ->
      state[CalculatorWidget.KEY_INPUT] = ""
      state[CalculatorWidget.KEY_OUTPUT] = ""
      state[CalculatorWidget.KEY_EQUAL_CLICKED] = false
    }
    CalculatorWidget().update(context, glanceId)
  }
}

internal class CopyResultAction : ActionCallback {
  companion object {
    private val EXTRA_OUTPUT = ActionParameters.Key<String>("digital.boll.rechner.extra.OUTPUT")

    fun create(output: String, groupingSeparator: String): Action =
      actionRunCallback<CopyResultAction>(
        actionParametersOf(EXTRA_OUTPUT to output.toCopyText(groupingSeparator))
      )
  }

  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    val output = parameters[EXTRA_OUTPUT]
    if (output.isNullOrEmpty()) return

    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Rechner", output))
  }
}

internal class RestartCalculatorWidget : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    CalculatorWidget().update(context, glanceId)
  }
}

internal fun launchAction(context: Context): Action =
  actionStartActivity(ComponentName(context, "digital.boll.rechner.MainActivity"))

internal fun openCalculationAction(context: Context, appWidgetId: Int): Action =
  actionStartActivity(
    Intent(Intent.ACTION_VIEW, deepLink(CalculatorStartRoute).toUri())
      .setClassName(context, "digital.boll.rechner.MainActivity")
      .setIdentifier("calculator_widget_$appWidgetId")
      .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
  )

suspend fun widgetCalculation(context: Context, intent: Intent): WidgetCalculation? {
  val appWidgetId =
    intent.getIntExtra(
      AppWidgetManager.EXTRA_APPWIDGET_ID,
      AppWidgetManager.INVALID_APPWIDGET_ID,
    )
  if (appWidgetId <= AppWidgetManager.INVALID_APPWIDGET_ID) return null
  return readWidgetCalculation {
    val provider = AppWidgetManager.getInstance(context).getAppWidgetInfo(appWidgetId)?.provider
    if (provider != ComponentName(context, CalculatorWidgetReceiver::class.java)) return@readWidgetCalculation null
    val glanceId = GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId)
    CalculatorWidget().getAppWidgetState<Preferences>(context, glanceId).calculation()
  }
}

internal suspend fun readWidgetCalculation(read: suspend () -> WidgetCalculation?): WidgetCalculation? =
  try {
    read()
  } catch (cancelled: CancellationException) {
    throw cancelled
  } catch (_: Exception) {
    null
  }

internal fun Preferences.calculation(): WidgetCalculation? {
  val input = this[CalculatorWidget.KEY_INPUT]
  if (input.isNullOrEmpty()) return null
  return WidgetCalculation(input, this[CalculatorWidget.KEY_EQUAL_CLICKED] ?: false)
}

internal suspend fun calculate(input: String, precision: Int): String =
  withContext(Dispatchers.Default) {
    if (input.isEmpty()) return@withContext ""
    if (!input.isExpression()) return@withContext ""

    return@withContext try {
      Expression(input).calculate().toFormattedString(precision).replace("-", Token.Operator.MINUS)
    } catch (e: Exception) {
      ""
    }
  }

internal fun String.toCopyText(groupingSeparator: String): String =
  replace(groupingSeparator, "").replace(Token.Operator.MINUS, "-")

internal fun String.addToken(token: String): String =
  TextFieldState(this, TextRange(length)).apply { this.addTokens(token) }.text.toString()

private fun String.addBracket(): String =
  TextFieldState(this, TextRange(length)).apply { this.addBracket() }.text.toString()
