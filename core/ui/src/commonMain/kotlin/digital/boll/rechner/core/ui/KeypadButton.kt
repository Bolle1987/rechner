/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2025 Elshan Agaev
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

package digital.boll.rechner.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.designsystem.icons.iconpack.Backspace
import digital.boll.rechner.core.designsystem.icons.iconpack.IconPack
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_clear
import rechner.core.common.generated.resources.common_comma
import rechner.core.common.generated.resources.common_delete
import rechner.core.common.generated.resources.keyboard_actan
import rechner.core.common.generated.resources.keyboard_arcos
import rechner.core.common.generated.resources.keyboard_arsin
import rechner.core.common.generated.resources.keyboard_brackets
import rechner.core.common.generated.resources.keyboard_cos
import rechner.core.common.generated.resources.keyboard_degree
import rechner.core.common.generated.resources.keyboard_divide
import rechner.core.common.generated.resources.keyboard_dot
import rechner.core.common.generated.resources.keyboard_equal
import rechner.core.common.generated.resources.keyboard_euler
import rechner.core.common.generated.resources.keyboard_exp
import rechner.core.common.generated.resources.keyboard_factorial
import rechner.core.common.generated.resources.keyboard_inverse
import rechner.core.common.generated.resources.keyboard_ln
import rechner.core.common.generated.resources.keyboard_log
import rechner.core.common.generated.resources.keyboard_minus
import rechner.core.common.generated.resources.keyboard_modulo
import rechner.core.common.generated.resources.keyboard_multiply
import rechner.core.common.generated.resources.keyboard_percent
import rechner.core.common.generated.resources.keyboard_pi
import rechner.core.common.generated.resources.keyboard_plus
import rechner.core.common.generated.resources.keyboard_power
import rechner.core.common.generated.resources.keyboard_power_10
import rechner.core.common.generated.resources.keyboard_radian
import rechner.core.common.generated.resources.keyboard_root
import rechner.core.common.generated.resources.keyboard_sin
import rechner.core.common.generated.resources.keyboard_tan

sealed interface KeypadButton {
  val label: KeyLabel
  val description: StringResource?

  data class KeypadButtonAdd(
    override val label: KeyLabel,
    override val description: StringResource?,
    val token: String,
  ) : KeypadButton

  data class KeypadButtonSimple(
    override val label: KeyLabel,
    override val description: StringResource?,
  ) : KeypadButton

  companion object {
    val Key0 = KeypadButtonAdd(KeyLabel.Text("0"), null, Token.Digit.DIGIT_0)
    val Key1 = KeypadButtonAdd(KeyLabel.Text("1"), null, Token.Digit.DIGIT_1)
    val Key2 = KeypadButtonAdd(KeyLabel.Text("2"), null, Token.Digit.DIGIT_2)
    val Key3 = KeypadButtonAdd(KeyLabel.Text("3"), null, Token.Digit.DIGIT_3)
    val Key4 = KeypadButtonAdd(KeyLabel.Text("4"), null, Token.Digit.DIGIT_4)
    val Key5 = KeypadButtonAdd(KeyLabel.Text("5"), null, Token.Digit.DIGIT_5)
    val Key6 = KeypadButtonAdd(KeyLabel.Text("6"), null, Token.Digit.DIGIT_6)
    val Key7 = KeypadButtonAdd(KeyLabel.Text("7"), null, Token.Digit.DIGIT_7)
    val Key8 = KeypadButtonAdd(KeyLabel.Text("8"), null, Token.Digit.DIGIT_8)
    val Key9 = KeypadButtonAdd(KeyLabel.Text("9"), null, Token.Digit.DIGIT_9)

    val KeyA = KeypadButtonAdd(KeyLabel.Text("A"), null, Token.Letter.LETTER_A)
    val KeyB = KeypadButtonAdd(KeyLabel.Text("B"), null, Token.Letter.LETTER_B)
    val KeyC = KeypadButtonAdd(KeyLabel.Text("C"), null, Token.Letter.LETTER_C)
    val KeyD = KeypadButtonAdd(KeyLabel.Text("D"), null, Token.Letter.LETTER_D)
    val KeyE = KeypadButtonAdd(KeyLabel.Text("E"), null, Token.Letter.LETTER_E)
    val KeyF = KeypadButtonAdd(KeyLabel.Text("F"), null, Token.Letter.LETTER_F)

    val AngleRadKey = KeypadButtonSimple(KeyLabel.Text("RAD"), Res.string.keyboard_radian)
    val AngleDegKey = KeypadButtonSimple(KeyLabel.Text("DEG"), Res.string.keyboard_degree)
    val BackspaceKey =
      KeypadButtonSimple(KeyLabel.Symbol(IconPack.Backspace), Res.string.common_delete)
    val BracketsKey = KeypadButtonSimple(KeyLabel.Text("( )"), Res.string.keyboard_brackets)
    val ClearKey = KeypadButtonSimple(KeyLabel.Text("AC"), Res.string.common_clear)
    val ClearCKey = KeypadButtonSimple(KeyLabel.Text("C"), Res.string.common_clear)
    val EqualKey = KeypadButtonSimple(KeyLabel.operator("="), Res.string.keyboard_equal)
    val InvKey = KeypadButtonSimple(KeyLabel.Text("INV"), Res.string.keyboard_inverse)

    val AcTanKey =
      KeypadButtonAdd(
        KeyLabel.superscript("tan", "−1"),
        Res.string.keyboard_actan,
        Token.Func.ACTAN_BRACKET,
      )
    val ArCosKey =
      KeypadButtonAdd(
        KeyLabel.superscript("cos", "−1"),
        Res.string.keyboard_arcos,
        Token.Func.ARCOS_BRACKET,
      )
    val ArSinKey =
      KeypadButtonAdd(
        KeyLabel.superscript("sin", "−1"),
        Res.string.keyboard_arsin,
        Token.Func.ARSIN_BRACKET,
      )
    val CommaKey = KeypadButtonAdd(KeyLabel.Text(","), Res.string.common_comma, Token.Digit.DOT)
    val CosKey =
      KeypadButtonAdd(KeyLabel.Text("cos"), Res.string.keyboard_cos, Token.Func.COS_BRACKET)
    val DotKey = KeypadButtonAdd(KeyLabel.Text("."), Res.string.keyboard_dot, Token.Digit.DOT)
    val DivideKey =
      KeypadButtonAdd(KeyLabel.operator("÷"), Res.string.keyboard_divide, Token.Operator.DIVIDE)
    val EulerKey = KeypadButtonAdd(KeyLabel.Text("e"), Res.string.keyboard_euler, Token.Const.E)
    val ExKey =
      KeypadButtonAdd(
        KeyLabel.superscript("e", "x"),
        Res.string.keyboard_exp,
        Token.Func.EXP_BRACKET,
      )
    val FactorialKey =
      KeypadButtonAdd(KeyLabel.Text("!"), Res.string.keyboard_factorial, Token.Operator.FACTORIAL)
    val MinusKey =
      KeypadButtonAdd(KeyLabel.operator("−"), Res.string.keyboard_minus, Token.Operator.MINUS)
    val ModuloKey =
      KeypadButtonAdd(KeyLabel.Text("#"), Res.string.keyboard_modulo, Token.Operator.MODULO)
    val MultiplyKey =
      KeypadButtonAdd(KeyLabel.operator("×"), Res.string.keyboard_multiply, Token.Operator.MULTIPLY)
    val LnKey = KeypadButtonAdd(KeyLabel.Text("ln"), Res.string.keyboard_ln, Token.Func.LN_BRACKET)
    val LogKey =
      KeypadButtonAdd(KeyLabel.Text("log"), Res.string.keyboard_log, Token.Func.LOG_BRACKET)
    val PercentKey =
      KeypadButtonAdd(KeyLabel.operator("%"), Res.string.keyboard_percent, Token.Operator.PERCENT)
    val PlusKey =
      KeypadButtonAdd(KeyLabel.operator("+"), Res.string.keyboard_plus, Token.Operator.PLUS)
    val PiKey = KeypadButtonAdd(KeyLabel.Text("π"), Res.string.keyboard_pi, Token.Const.PI)
    val PowerKey =
      KeypadButtonAdd(KeyLabel.Text("^"), Res.string.keyboard_power, Token.Operator.POWER)
    val Power10Key =
      KeypadButtonAdd(
        KeyLabel.superscript("10", "x"),
        Res.string.keyboard_power_10,
        Token.Digit.DIGIT_1 + Token.Digit.DIGIT_0 + Token.Operator.POWER,
      )
    val RootKey = KeypadButtonAdd(KeyLabel.Text("√"), Res.string.keyboard_root, Token.Operator.SQRT)
    val SinKey =
      KeypadButtonAdd(KeyLabel.Text("sin"), Res.string.keyboard_sin, Token.Func.SIN_BRACKET)
    val TanKey =
      KeypadButtonAdd(KeyLabel.Text("tan"), Res.string.keyboard_tan, Token.Func.TAN_BRACKET)
  }
}

@Composable
fun KeypadButtonTransparent(
  modifier: Modifier,
  button: KeypadButton.KeypadButtonAdd,
  height: Float,
  onClick: (String) -> Unit,
) =
  KeyboardButtonTransparent(
    modifier = modifier,
    label = button.label,
    contentDescription = button.description?.let { stringResource(it) },
    contentHeight = height,
  ) {
    onClick(button.token)
  }

@Composable
fun KeypadButtonTransparent(
  modifier: Modifier,
  button: KeypadButton.KeypadButtonSimple,
  height: Float,
  onClick: () -> Unit,
) =
  KeyboardButtonTransparent(
    modifier = modifier,
    label = button.label,
    contentDescription = button.description?.let { stringResource(it) },
    contentHeight = height,
    onClick = onClick,
  )

@Composable
fun KeypadButtonFilled(
  modifier: Modifier,
  button: KeypadButton.KeypadButtonAdd,
  height: Float,
  onClick: (String) -> Unit,
) =
  KeyboardButtonFilled(
    modifier = modifier,
    label = button.label,
    contentDescription = button.description?.let { stringResource(it) },
    contentHeight = height,
  ) {
    onClick(button.token)
  }

@Composable
fun KeypadButtonFilledPrimary(
  modifier: Modifier,
  button: KeypadButton.KeypadButtonSimple,
  height: Float,
  onClick: () -> Unit,
) =
  KeyboardButtonFilledPrimary(
    modifier = modifier,
    label = button.label,
    contentDescription = button.description?.let { stringResource(it) },
    contentHeight = height,
    onClick = onClick,
  )

@Composable
fun KeypadButtonLight(
  modifier: Modifier,
  button: KeypadButton.KeypadButtonAdd,
  height: Float,
  onClick: (String) -> Unit,
) =
  KeyboardButtonLight(
    modifier = modifier,
    label = button.label,
    contentDescription = button.description?.let { stringResource(it) },
    contentHeight = height,
  ) {
    onClick(button.token)
  }

@Composable
fun KeypadButtonLight(
  modifier: Modifier,
  button: KeypadButton.KeypadButtonSimple,
  height: Float,
  onLongClick: () -> Unit,
  onClick: () -> Unit,
) =
  KeyboardButtonLight(
    modifier = modifier,
    label = button.label,
    contentDescription = button.description?.let { stringResource(it) },
    contentHeight = height,
    onLongClick = onLongClick,
    onClick = onClick,
  )
