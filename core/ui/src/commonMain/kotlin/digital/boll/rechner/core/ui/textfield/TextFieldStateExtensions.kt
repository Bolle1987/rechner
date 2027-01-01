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

package digital.boll.rechner.core.ui.textfield

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.delete
import androidx.compose.foundation.text.input.placeCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.TextRange
import androidx.lifecycle.SavedStateHandle
import digital.boll.rechner.core.common.Token
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce

private val binaryOperators = setOf(
  Token.Operator.PLUS, Token.Operator.MINUS, Token.Operator.MULTIPLY,
  Token.Operator.DIVIDE, Token.Operator.POWER, Token.Operator.MODULO,
)

fun TextFieldState.addTokens(tokens: String) {
  val expression = text.toString()
  var start = selection.min
  var end = selection.max
  var replacement = tokens

  if (tokens in binaryOperators) {
    val minus = tokens == Token.Operator.MINUS
    while (start > 0) {
      val left = expression.tokenAhead(start)
      val replaceLeft = if (minus) {
        left == Token.Operator.PLUS || left == Token.Operator.MINUS
      } else {
        left in binaryOperators || left == Token.Operator.SQRT
      }
      if (!replaceLeft) break
      start -= left.length
    }
    if (!minus && (start == 0 || expression.tokenAhead(start).endsWith('('))) {
      replacement = ""
    } else {
      val right = expression.tokenAfter(end)
      if (right in binaryOperators) {
        val previous = expression.tokenAhead(end)
        val unaryMinus = right == Token.Operator.MINUS &&
          (previous.isEmpty() || previous in binaryOperators || previous == Token.Operator.SQRT || previous.endsWith('('))
        if (minus || !unaryMinus) end += right.length
      }
    }
  } else if (tokens == Token.Digit.DOT) {
    val left = expression.substring(0, start).takeLastWhile { it in '0'..'9' || it == '.' }
    val right = expression.substring(end).takeWhile { it in '0'..'9' || it == '.' }
    if ('.' in left.dropLast(1) || '.' in right.drop(1)) return
    if (left.endsWith('.')) start--
    if (right.startsWith('.')) end++
  }

  edit {
    replace(start, end, replacement)
    selection = TextRange(start + replacement.length)
  }
}

fun TextFieldState.addBracket() {
  val subStringBeforeCursor = text.substring(0..<selection.min)

  // Always open when empty in front
  if (subStringBeforeCursor.isEmpty()) {
    addTokens(Token.Operator.LEFT_BRACKET)
    return
  }

  // Always close before operator
  val openBeforeOperators =
    listOf(
      Token.Operator.MULTIPLY,
      Token.Operator.DIVIDE,
      Token.Operator.PLUS,
      Token.Operator.MINUS,
      Token.Operator.POWER,
    )
  if (text.toString().tokenAfter(selection.min) in openBeforeOperators) {
    addTokens(Token.Operator.RIGHT_BRACKET)
    return
  }

  // Always open when balanced in front
  val leftBracketChar: Char = Token.Operator.LEFT_BRACKET.first()
  val rightBracketChar: Char = Token.Operator.RIGHT_BRACKET.first()
  var balance = 0
  subStringBeforeCursor.forEach {
    if (it == leftBracketChar) balance += 1
    if (it == rightBracketChar) balance -= 1
  }
  if (balance == 0) {
    addTokens(Token.Operator.LEFT_BRACKET)
    return
  }

  // Always open after operator
  val openAfterOperators =
    listOf(
      Token.Operator.MULTIPLY,
      Token.Operator.DIVIDE,
      Token.Operator.PLUS,
      Token.Operator.MINUS,
      Token.Operator.POWER,
      Token.Operator.LEFT_BRACKET,
    ) + Token.Func.allWithOpeningBracket
  if (text.toString().tokenAhead(selection.min) in openAfterOperators) {
    addTokens(Token.Operator.LEFT_BRACKET)
    return
  }

  addTokens(Token.Operator.RIGHT_BRACKET)
}

fun TextFieldState.deleteTokens() {
  val deleteRangeStart =
    when (selection.max) {
      // Don't delete if at the start of the text field
      0 -> return
      // We don't have anything selected (cursor in one position)
      // like this 1234|56 => after deleting will be like this 123|56
      // Cursor moved one symbol left
      selection.min -> selection.min - text.toString().tokenLengthAhead(selection.max)
      // We have multiple symbols selected
      // like this 123[45]6 => after deleting will be like this 123|6
      // Cursor will be placed where selection start was
      else -> selection.min
    }

  this.edit { delete(deleteRangeStart, selection.max) }
}

fun TextFieldState.placeCursorAtTheEnd() = edit { placeCursorAtEnd() }

/**
 * Tries to get a [TextFieldState]. Places cursor at the end.
 *
 * @param key Key to find
 * @return [TextFieldState] with cursor at the end.
 * @receiver [SavedStateHandle] Where to look for.
 */
fun SavedStateHandle.getTextFieldState(key: String): TextFieldState =
  with(get(key) ?: "") { TextFieldState(this, TextRange(this.length)) }

@OptIn(FlowPreview::class)
fun TextFieldState.observe(debounceMs: Long = TEXT_FIELD_STATE_DEBOUNCE_MS) =
  snapshotFlow { this.text }.debounce(debounceMs)

private const val TEXT_FIELD_STATE_DEBOUNCE_MS = 50L
